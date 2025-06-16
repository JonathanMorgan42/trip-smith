package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.googleroutes.GoogleRoutesResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.GasType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Transportation;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TransportationMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TransportationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.GoogleRoutesService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TransportationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ActiveProfiles({"test"})
@ExtendWith(MockitoExtension.class)
public class TransportationServiceTest {

    @Mock
    private TransportationRepository transportationRepository;

    @Mock
    private TripService tripService;

    @Mock
    private TransportationMapper transportationMapper;

    @Mock
    private GoogleRoutesService googleRoutesService;

    @InjectMocks
    private TransportationServiceImpl transportationService;

    private TransportationCreateDto createSampleTransportationCreateDto(TransportationMode mode) {
        return new TransportationCreateDto(
            mode,
            "Vienna, Austria",
            "Salzburg, Austria",
            new BigDecimal("45.50"),
            new BigDecimal("1.45"),
            GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 9, 0),
            LocalDateTime.of(2025, 6, 10, 11, 30),
            false,
            false,
            false
        );
    }

    private TransportationDto createSampleTransportationDto(long id, long tripId, TransportationMode mode) {
        return new TransportationDto(id, tripId,
            mode, "encodedPolylineData123", 15000, 1800, "Vienna, Austria", "Salzburg, Austria",
            new BigDecimal("45.50"), new BigDecimal("1.45"), GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 9, 0), LocalDateTime.of(2025, 6, 10, 11, 30),
            false, false, false);
    }

    private GoogleRoutesResponseDto createMockGoogleRoutesResponse() {
        return new GoogleRoutesResponseDto(
            List.of(new GoogleRoutesResponseDto.Route(
                15000,
                "1800s",
                new GoogleRoutesResponseDto.Polyline("encodedPolylineData123"),
                new GoogleRoutesResponseDto.FuelConsumption(2500000L)
            ))
        );
    }

    static Stream<Arguments> provideTransportationModes() {
        return Stream.of(
            Arguments.of(TransportationMode.DRIVE),
            Arguments.of(TransportationMode.WALK),
            Arguments.of(TransportationMode.TRANSIT),
            Arguments.of(TransportationMode.FLIGHT),
            Arguments.of(TransportationMode.BICYCLE)
        );
    }

    @ParameterizedTest
    @MethodSource("provideTransportationModes")
    public void createTransportation_withValidTransportationMode_returnsCreatedDto(TransportationMode mode) {
        Long tripId = 1L;
        TransportationCreateDto createDto = createSampleTransportationCreateDto(mode);

        Trip trip = new Trip("Test Trip", LocalDate.of(2025, 6, 10), LocalDate.of(2025, 6, 15));
        trip.setId(tripId);

        Transportation transportationToSave = new Transportation();
        Transportation savedTransportation = new Transportation();
        savedTransportation.setId(100L);
        savedTransportation.setTrip(trip);

        TransportationDto expectedDto = createSampleTransportationDto(100L, tripId, mode);

        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToSave);
        when(tripService.getTripEntityById(tripId)).thenReturn(trip);
        when(transportationRepository.save(any(Transportation.class))).thenReturn(savedTransportation);
        when(transportationMapper.entityToTransportationDto(savedTransportation)).thenReturn(expectedDto);

        if (mode == TransportationMode.DRIVE) {
            GoogleRoutesResponseDto mockResponse = createMockGoogleRoutesResponse();
            when(googleRoutesService.getRoute(any(), any(), any(), any(), any(), any(), any())).thenReturn(mockResponse);
            when(googleRoutesService.getEncodedPolyline(any())).thenReturn("encodedPolylineData123");
            when(googleRoutesService.getDurationSeconds(any())).thenReturn(1800);
            when(googleRoutesService.getDistanceMeters(any())).thenReturn(15000);
            when(googleRoutesService.calculateEstimatedCost(any(), any())).thenReturn(new BigDecimal("45.50"));
        } else if (mode == TransportationMode.WALK || mode == TransportationMode.TRANSIT || mode == TransportationMode.BICYCLE) {
            GoogleRoutesResponseDto mockResponse = new GoogleRoutesResponseDto(
                List.of(new GoogleRoutesResponseDto.Route(
                    15000,
                    "1800s",
                    new GoogleRoutesResponseDto.Polyline("encodedPolylineData123"),
                    null
                ))
            );
            when(googleRoutesService.getRoute(any(), any(), any(), any(), any(), any(), any())).thenReturn(mockResponse);
            when(googleRoutesService.getEncodedPolyline(any())).thenReturn("encodedPolylineData123");
            when(googleRoutesService.getDurationSeconds(any())).thenReturn(1800);
            when(googleRoutesService.getDistanceMeters(any())).thenReturn(15000);
        }

        TransportationDto result = transportationService.createTransportation(tripId, createDto);

        assertNotNull(result);
        assertEquals(expectedDto, result);
    }

    @Test
    public void createTransportation_withoutTripId_throwsException() {
        TransportationCreateDto createDto = createSampleTransportationCreateDto(TransportationMode.DRIVE);

        assertThrows(Exception.class, () -> transportationService.createTransportation(null, createDto));
    }

    @Test
    public void createTransportation_whenTripNotFound_throwsNotFoundException() {
        Long nonExistentTripId = 999L;
        TransportationCreateDto createDto = createSampleTransportationCreateDto(TransportationMode.DRIVE);
        Transportation transportationToCreate = new Transportation();

        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToCreate);
        when(tripService.getTripEntityById(nonExistentTripId)).thenThrow(new NotFoundException("Trip not found"));

        assertThrows(NotFoundException.class, () -> transportationService.createTransportation(nonExistentTripId, createDto));
    }

    @Test
    public void createTransportation_whenRepositorySaveFails_throwsRuntimeException() {
        Long tripId = 1L;
        TransportationCreateDto createDto = createSampleTransportationCreateDto(TransportationMode.DRIVE);

        Trip trip = new Trip();
        trip.setId(tripId);
        Transportation transportationToCreate = new Transportation();

        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToCreate);
        when(tripService.getTripEntityById(tripId)).thenReturn(trip);
        when(transportationRepository.save(any(Transportation.class))).thenThrow(new RuntimeException("Database error"));

        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> transportationService.createTransportation(tripId, createDto));
        assertEquals("Failed to create transportation", exception.getMessage());
    }
}