package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.GasType;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;
import at.ac.tuwien.sepr.groupphase.backend.service.GoogleRoutesService;
import at.ac.tuwien.sepr.groupphase.backend.utils.TransportationBuilders;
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
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
             -2L,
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

    private void setupGoogleRoutesMocking(TransportationMode mode) {
        if (mode == TransportationMode.DRIVE) {
            when(googleRoutesService.getRoute(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(TransportationBuilders.defaultGoogleRoutesResponseDrive().build());
            when(googleRoutesService.calculateEstimatedCost(any(), any())).thenReturn(new BigDecimal("45.50"));
        } else if (mode.supportsGoogleRoutes()) {
            when(googleRoutesService.getRoute(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(TransportationBuilders.defaultGoogleRoutesResponseNonDrive().build());
        }

        if (mode == TransportationMode.DRIVE || mode.supportsGoogleRoutes()) {
            when(googleRoutesService.getEncodedPolyline(any())).thenReturn("encodedPolylineData123");
            when(googleRoutesService.getDurationSeconds(any())).thenReturn(1800);
            when(googleRoutesService.getDistanceMeters(any())).thenReturn(15000);
        }
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_success() throws Exception {
        setupGoogleRoutesMocking(TransportationMode.DRIVE);

        TransportationCreateDto createDto = new TransportationCreateDto(
             -2L,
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
        setupGoogleRoutesMocking(mode);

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
             -2L,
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
             -2L,
            TransportationMode.DRIVE,
            "Vienna, Austria",
            "Salzburg, Austria",
            new BigDecimal("45.50"),
            new BigDecimal("1.45"),
            GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 11, 30), // departure after arrival
            LocalDateTime.of(2025, 6, 10, 9, 0),
            false, false, false);

        setupGoogleRoutesMocking(TransportationMode.DRIVE);

        mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_withNonExistentTrip_returnsNotFound() throws Exception {
        setupGoogleRoutesMocking(TransportationMode.DRIVE);

        TransportationCreateDto createDto = createSampleTransportationCreateDto(TransportationMode.DRIVE);

        mockMvc.perform(post("/api/v1/trips/99999/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_withoutCityId_returnsUnprocessableEntity() throws Exception {
        TransportationCreateDto createDto = new TransportationCreateDto(
            null,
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
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getTransportationById_success() throws Exception {
        setupGoogleRoutesMocking(TransportationMode.DRIVE);

        TransportationCreateDto createDto = new TransportationCreateDto(
             -2L,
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
        when(googleRoutesService.getRoute(any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(TransportationBuilders.defaultGoogleRoutesResponseDrive().build())
            .thenReturn(TransportationBuilders.defaultGoogleRoutesResponseNonDrive().build());
        when(googleRoutesService.getEncodedPolyline(any())).thenReturn("encodedPolylineData123");
        when(googleRoutesService.getDurationSeconds(any())).thenReturn(1800).thenReturn(1200);
        when(googleRoutesService.getDistanceMeters(any())).thenReturn(15000).thenReturn(2000);
        when(googleRoutesService.calculateEstimatedCost(any(), any())).thenReturn(new BigDecimal("45.50"));

        TransportationCreateDto createDto1 = new TransportationCreateDto(
             -2L,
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
             -2L,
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

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void deleteTransportation_success() throws Exception {
        mockMvc.perform(get("/api/v1/transportations/-1"))
            .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/transportations/-1"))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/transportations/-1"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void deleteTransportation_notAllowed_ReturnsForbidden() throws Exception {
        mockMvc.perform(delete("/api/v1/transportations/-1"))
            .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void updateTransportation_success() throws Exception {
        TransportationUpdateDto updateDto = new TransportationUpdateDto(
            -2L,
            TransportationMode.WALK,
            "Updated Address A",
            "Updated Address B",
            new BigDecimal("15.30"),
            new BigDecimal("1.80"),
            GasType.HYBRID,
            LocalDateTime.of(2025, 6, 11, 10, 0),
            LocalDateTime.of(2025, 6, 11, 11, 0),
            true,
            false,
            true
        );

        mockMvc.perform(put("/api/v1/transportations/-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
            .andExpect(status().isOk())
            .andReturn();
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void updateTransportation_notFound() throws Exception {
        TransportationUpdateDto updateDto = new TransportationUpdateDto(
            -2L,
            TransportationMode.DRIVE,
            "Dummy Address A",
            "Dummy Address B",
            new BigDecimal("20.00"),
            new BigDecimal("1.50"),
            GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 11, 12, 0),
            LocalDateTime.of(2025, 6, 11, 14, 0),
            false,
            false,
            false
        );

        mockMvc.perform(put("/api/v1/transportations/99999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void updateTransportation_withInvalidTransportationMode_returnsUnprocessableEntity() throws Exception {
        TransportationUpdateDto updateDto = new TransportationUpdateDto(
            -2L,
            null,
            "Invalid Address X",
            "Invalid Address Y",
            new BigDecimal("30.00"),
            new BigDecimal("2.00"),
            GasType.DIESEL,
            LocalDateTime.of(2025, 6, 11, 14, 0),
            LocalDateTime.of(2025, 6, 11, 16, 0),
            true,
            true,
            true
        );

        mockMvc.perform(put("/api/v1/transportations/-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void updateTransportation_notAllowed_returnsForbidden() throws Exception {
        TransportationUpdateDto updateDto = new TransportationUpdateDto(
            -2L,
            TransportationMode.DRIVE,
            "Unauthorized Update Address A",
            "Unauthorized Update Address B",
            new BigDecimal("25.00"),
            new BigDecimal("1.75"),
            GasType.ELECTRIC,
            LocalDateTime.of(2025, 6, 12, 10, 0),
            LocalDateTime.of(2025, 6, 12, 13, 0),
            false,
            false,
            false
        );

        mockMvc.perform(put("/api/v1/transportations/-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
            .andExpect(status().isForbidden());
    }
}