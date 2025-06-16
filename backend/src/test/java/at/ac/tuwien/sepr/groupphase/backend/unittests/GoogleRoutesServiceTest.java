package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.googleroutes.GoogleRoutesResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.GasType;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.GoogleRoutesServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ActiveProfiles({"test"})
@ExtendWith(MockitoExtension.class)
public class GoogleRoutesServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private GoogleRoutesServiceImpl googleRoutesService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(googleRoutesService, "apiKey", "test-api-key");
    }

    @Test
    public void getRoute_driveMode_success() {
        String startAddress = "Vienna, Austria";
        String endAddress = "Salzburg, Austria";
        TransportationMode transportationMode = TransportationMode.DRIVE;
        Boolean avoidTolls = true;
        Boolean avoidHighways = false;
        Boolean avoidFerries = true;
        GasType gasType = GasType.GASOLINE;

        GoogleRoutesResponseDto expectedResponse = new GoogleRoutesResponseDto(
            List.of(new GoogleRoutesResponseDto.Route(
                15000,
                "1800s",
                new GoogleRoutesResponseDto.Polyline("encodedPolylineData123"),
                new GoogleRoutesResponseDto.FuelConsumption(2500000L)
            ))
        );

        when(restTemplate.exchange(
            eq("https://routes.googleapis.com/directions/v2:computeRoutes"),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(GoogleRoutesResponseDto.class)
        )).thenReturn(ResponseEntity.ok(expectedResponse));

        GoogleRoutesResponseDto result = googleRoutesService.getRoute(startAddress, endAddress,
            transportationMode, avoidTolls, avoidHighways, avoidFerries, gasType);

        assertNotNull(result);
        assertEquals(1, result.routes().size());
        assertEquals(15000, result.routes().get(0).distanceMeters());
        assertEquals("1800s", result.routes().get(0).duration());
        assertEquals("encodedPolylineData123", result.routes().get(0).polyline().encodedPolyline());
        assertEquals(2500000L, result.routes().get(0).fuelConsumption().fuelConsumptionMicroliters());
    }

    @Test
    public void getRoute_nonDriveMode_success() {
        String startAddress = "Station A";
        String endAddress = "Station B";
        TransportationMode transportationMode = TransportationMode.WALK;

        GoogleRoutesResponseDto expectedResponse = new GoogleRoutesResponseDto(
            List.of(new GoogleRoutesResponseDto.Route(
                2000,
                "1200s",
                new GoogleRoutesResponseDto.Polyline("walkPolylineData"),
                null
            ))
        );

        when(restTemplate.exchange(
            eq("https://routes.googleapis.com/directions/v2:computeRoutes"),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(GoogleRoutesResponseDto.class)
        )).thenReturn(ResponseEntity.ok(expectedResponse));

        GoogleRoutesResponseDto result = googleRoutesService.getRoute(startAddress, endAddress,
            transportationMode, null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.routes().size());
        assertEquals(2000, result.routes().get(0).distanceMeters());
        assertEquals("1200s", result.routes().get(0).duration());
        assertEquals("walkPolylineData", result.routes().get(0).polyline().encodedPolyline());
        assertNull(result.routes().get(0).fuelConsumption());
    }

    @Test
    public void getRoute_apiFailure_throwsRuntimeException() {
        String startAddress = "Invalid Address";
        String endAddress = "Another Invalid Address";
        TransportationMode transportationMode = TransportationMode.DRIVE;

        when(restTemplate.exchange(
            eq("https://routes.googleapis.com/directions/v2:computeRoutes"),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(GoogleRoutesResponseDto.class)
        )).thenThrow(new RuntimeException("API Error"));

        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> googleRoutesService.getRoute(startAddress, endAddress, transportationMode,
                null, null, null, null));
        assertEquals("Failed to get route information", exception.getMessage());
    }

    @Test
    public void getDurationSeconds_validResponse_returnsSeconds() {
        GoogleRoutesResponseDto response = new GoogleRoutesResponseDto(
            List.of(new GoogleRoutesResponseDto.Route(
                15000,
                "1800s",
                null,
                null
            ))
        );
        Integer result = googleRoutesService.getDurationSeconds(response);
        assertEquals(1800, result);
    }

    @Test
    public void getDistanceMeters_validResponse_returnsDistance() {
        GoogleRoutesResponseDto response = new GoogleRoutesResponseDto(
            List.of(new GoogleRoutesResponseDto.Route(
                15000,
                "1800s",
                null,
                null
            ))
        );
        Integer result = googleRoutesService.getDistanceMeters(response);
        assertEquals(15000, result);
    }

    @Test
    public void getEncodedPolyline_validResponse_returnsPolyline() {
        GoogleRoutesResponseDto response = new GoogleRoutesResponseDto(
            List.of(new GoogleRoutesResponseDto.Route(
                15000,
                "1800s",
                new GoogleRoutesResponseDto.Polyline("encodedPolylineData123"),
                null
            ))
        );
        String result = googleRoutesService.getEncodedPolyline(response);
        assertEquals("encodedPolylineData123", result);
    }

    @Test
    public void getFuelConsumptionMicroliters_validResponse_returnsFuelConsumption() {
        GoogleRoutesResponseDto response = new GoogleRoutesResponseDto(
            List.of(new GoogleRoutesResponseDto.Route(
                15000,
                "1800s",
                null,
                new GoogleRoutesResponseDto.FuelConsumption(2500000L)
            ))
        );
        Long result = googleRoutesService.getFuelConsumptionMicroliters(response);
        assertEquals(2500000L, result);
    }

    @Test
    public void calculateEstimatedCost_validData_returnsCalculatedCost() {
        GoogleRoutesResponseDto response = new GoogleRoutesResponseDto(
            List.of(new GoogleRoutesResponseDto.Route(
                15000,
                "1800s",
                null,
                new GoogleRoutesResponseDto.FuelConsumption(2500000L)
            ))
        );
        BigDecimal fuelPricePerLiter = new BigDecimal("1.45");
        BigDecimal result = googleRoutesService.calculateEstimatedCost(response, fuelPricePerLiter);
        assertNotNull(result);
        assertEquals(new BigDecimal("3.63"), result);
    }
}