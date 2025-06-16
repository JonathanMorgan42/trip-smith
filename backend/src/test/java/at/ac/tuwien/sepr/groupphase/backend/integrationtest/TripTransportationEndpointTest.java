package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.googleroutes.GoogleRoutesResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.GasType;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;
import at.ac.tuwien.sepr.groupphase.backend.service.GoogleRoutesService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
@ActiveProfiles({"test", "generateData"})
public class TripTransportationEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GoogleRoutesService googleRoutesService;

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

    private GoogleRoutesResponseDto createMockGoogleRoutesResponseNonDrive() {
        return new GoogleRoutesResponseDto(
            List.of(new GoogleRoutesResponseDto.Route(
                15000,
                "1800s",
                new GoogleRoutesResponseDto.Polyline("encodedPolylineData123"),
                null
            ))
        );
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_success() throws Exception {
        GoogleRoutesResponseDto mockResponse = createMockGoogleRoutesResponse();
        when(googleRoutesService.getRoute(any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(mockResponse);
        when(googleRoutesService.getEncodedPolyline(any())).thenReturn("encodedPolylineData123");
        when(googleRoutesService.getDurationSeconds(any())).thenReturn(1800);
        when(googleRoutesService.getDistanceMeters(any())).thenReturn(15000);
        when(googleRoutesService.calculateEstimatedCost(any(), any())).thenReturn(new BigDecimal("45.50"));

        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.DRIVE,
            "Vienna, Austria",
            "Salzburg, Austria",
            new BigDecimal("45.50"),
            new BigDecimal("1.45"),
            GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 9, 0),
            LocalDateTime.of(2025, 6, 10, 11, 30),
            false, false, false);

        mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isCreated());
    }

    static Stream<Arguments> provideTransportationModes() {
        return Stream.of(
            Arguments.of(TransportationMode.DRIVE, "DRIVE"),
            Arguments.of(TransportationMode.WALK, "WALK"),
            Arguments.of(TransportationMode.TRANSIT, "TRANSIT"),
            Arguments.of(TransportationMode.FLIGHT, "FLIGHT"),
            Arguments.of(TransportationMode.BICYCLE, "BICYCLE")
        );
    }

    @ParameterizedTest
    @MethodSource("provideTransportationModes")
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_withValidTransportationMode_returnsCreated(TransportationMode mode, String modeString) throws Exception {
        if (mode == TransportationMode.DRIVE) {
            GoogleRoutesResponseDto mockResponse = createMockGoogleRoutesResponse();
            when(googleRoutesService.getRoute(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(mockResponse);
            when(googleRoutesService.getEncodedPolyline(any())).thenReturn("encodedPolylineData123");
            when(googleRoutesService.getDurationSeconds(any())).thenReturn(1800);
            when(googleRoutesService.getDistanceMeters(any())).thenReturn(15000);
            when(googleRoutesService.calculateEstimatedCost(any(), any())).thenReturn(new BigDecimal("45.50"));
        } else if (mode.supportsGoogleRoutes()) {
            GoogleRoutesResponseDto mockResponse = createMockGoogleRoutesResponseNonDrive();
            when(googleRoutesService.getRoute(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(mockResponse);
            when(googleRoutesService.getEncodedPolyline(any())).thenReturn("encodedPolylineData123");
            when(googleRoutesService.getDurationSeconds(any())).thenReturn(1800);
            when(googleRoutesService.getDistanceMeters(any())).thenReturn(15000);
        }

        TransportationCreateDto createDto = createSampleTransportationCreateDto(mode);

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"transportationMode\":\"" + modeString + "\""));
        assertTrue(responseBody.contains("\"startAddress\":\"Vienna, Austria\""));
        assertTrue(responseBody.contains("\"endAddress\":\"Salzburg, Austria\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_withNullTransportationMode_returnsUnprocessableEntity() throws Exception {
        TransportationCreateDto createDto = new TransportationCreateDto(
            null,
            "Vienna, Austria",
            "Salzburg, Austria",
            new BigDecimal("45.50"),
            new BigDecimal("1.45"),
            GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 9, 0),
            LocalDateTime.of(2025, 6, 10, 11, 30),
            false, false, false);

        mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_withInvalidDateTimeRange_returnsUnprocessableEntity() throws Exception {
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.DRIVE,
            "Vienna, Austria",
            "Salzburg, Austria",
            new BigDecimal("45.50"),
            new BigDecimal("1.45"),
            GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 11, 30), // departure after arrival
            LocalDateTime.of(2025, 6, 10, 9, 0),
            false, false, false);

        GoogleRoutesResponseDto mockResponse = createMockGoogleRoutesResponse();
        when(googleRoutesService.getRoute(any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(mockResponse);
        when(googleRoutesService.getEncodedPolyline(any())).thenReturn("encodedPolylineData123");
        when(googleRoutesService.getDurationSeconds(any())).thenReturn(1800);
        when(googleRoutesService.getDistanceMeters(any())).thenReturn(15000);
        when(googleRoutesService.calculateEstimatedCost(any(), any())).thenReturn(new BigDecimal("45.50"));

        mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_withNonExistentTrip_returnsNotFound() throws Exception {
        GoogleRoutesResponseDto mockResponse = createMockGoogleRoutesResponse();
        when(googleRoutesService.getRoute(any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(mockResponse);
        when(googleRoutesService.getEncodedPolyline(any())).thenReturn("encodedPolylineData123");
        when(googleRoutesService.getDurationSeconds(any())).thenReturn(1800);
        when(googleRoutesService.getDistanceMeters(any())).thenReturn(15000);
        when(googleRoutesService.calculateEstimatedCost(any(), any())).thenReturn(new BigDecimal("45.50"));

        TransportationCreateDto createDto = createSampleTransportationCreateDto(TransportationMode.DRIVE);

        mockMvc.perform(post("/api/v1/trips/99999/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getTransportationById_success() throws Exception {
        GoogleRoutesResponseDto mockResponse = createMockGoogleRoutesResponse();
        when(googleRoutesService.getRoute(any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(mockResponse);
        when(googleRoutesService.getEncodedPolyline(any())).thenReturn("encodedPolylineData123");
        when(googleRoutesService.getDurationSeconds(any())).thenReturn(1800);
        when(googleRoutesService.getDistanceMeters(any())).thenReturn(15000);
        when(googleRoutesService.calculateEstimatedCost(any(), any())).thenReturn(new BigDecimal("45.50"));

        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.DRIVE,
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

        MvcResult createResult = mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String createResponseBody = createResult.getResponse().getContentAsString();
        String id = createResponseBody.split("\"id\":")[1].split(",")[0];

        MvcResult getResult = mockMvc.perform(get("/api/v1/transportations/" + id))
            .andExpect(status().isOk())
            .andReturn();

        String getResponseBody = getResult.getResponse().getContentAsString();
        assertTrue(getResponseBody.contains("\"transportationMode\":\"DRIVE\""));
        assertTrue(getResponseBody.contains("\"startAddress\":\"Vienna, Austria\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getTransportationById_notFound_fails() throws Exception {
        mockMvc.perform(get("/api/v1/transportations/99999"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getTransportationsByTripId_success() throws Exception {
        GoogleRoutesResponseDto mockDriveResponse = createMockGoogleRoutesResponse();
        GoogleRoutesResponseDto mockWalkResponse = createMockGoogleRoutesResponseNonDrive();

        when(googleRoutesService.getRoute(any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(mockDriveResponse)
            .thenReturn(mockWalkResponse);
        when(googleRoutesService.getEncodedPolyline(any())).thenReturn("encodedPolylineData123");
        when(googleRoutesService.getDurationSeconds(any())).thenReturn(1800).thenReturn(1200);
        when(googleRoutesService.getDistanceMeters(any())).thenReturn(15000).thenReturn(2000);
        when(googleRoutesService.calculateEstimatedCost(any(), any())).thenReturn(new BigDecimal("45.50"));

        TransportationCreateDto createDto1 = new TransportationCreateDto(
            TransportationMode.DRIVE,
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

        TransportationCreateDto createDto2 = new TransportationCreateDto(
            TransportationMode.WALK,
            "Hotel",
            "Museum",
            null,
            null,
            null,
            LocalDateTime.of(2025, 6, 10, 14, 0),
            LocalDateTime.of(2025, 6, 10, 14, 20),
            null,
            null,
            null
        );

        mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto1)))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto2)))
            .andExpect(status().isCreated());

        MvcResult result = mockMvc.perform(get("/api/v1/trips/-1/transportations"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"transportationMode\":\"DRIVE\""));
        assertTrue(responseBody.contains("\"transportationMode\":\"WALK\""));
        assertTrue(responseBody.startsWith("["));
    }
}