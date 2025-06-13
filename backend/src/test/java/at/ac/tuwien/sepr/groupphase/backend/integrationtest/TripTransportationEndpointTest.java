package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.GasType;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;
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

    private TransportationCreateDto createSampleTransportationCreateDto(TransportationMode mode) {
        return new TransportationCreateDto(
            mode, "encodedPolylineData123", 15000, 1800,
            "Vienna, Austria", "Salzburg, Austria", new BigDecimal("45.50"),
            new BigDecimal("1.45"), GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 9, 0),
            LocalDateTime.of(2025, 6, 10, 11, 30),
            false, false, false);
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
            null, "encodedPolylineData123", 15000, 1800,
            "Vienna, Austria", "Salzburg, Austria", new BigDecimal("45.50"),
            new BigDecimal("1.45"), GasType.GASOLINE,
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
            TransportationMode.DRIVE, "encodedPolylineData123", 15000, 1800,
            "Vienna, Austria", "Salzburg, Austria", new BigDecimal("45.50"),
            new BigDecimal("1.45"), GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 11, 30), // departure after arrival
            LocalDateTime.of(2025, 6, 10, 9, 0),
            false, false, false);

        mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_withNonExistentTrip_returnsNotFound() throws Exception {
        TransportationCreateDto createDto = createSampleTransportationCreateDto(TransportationMode.DRIVE);

        mockMvc.perform(post("/api/v1/trips/99999/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isNotFound());
    }
}