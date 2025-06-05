package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.GasType;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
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

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_success() throws Exception {
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.DRIVE,
            "encodedPolylineData123",
            15000,
            1800,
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

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"transportationMode\":\"DRIVE\""));
        assertTrue(responseBody.contains("\"startAddress\":\"Vienna, Austria\""));
        assertTrue(responseBody.contains("\"endAddress\":\"Salzburg, Austria\""));
        assertTrue(responseBody.contains("\"gasType\":\"GASOLINE\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_walk_success() throws Exception {
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.WALK,
            "walkingPolyline",
            2000,
            1200,
            "Hotel",
            "Museum",
            null,
            null,
            null,
            LocalDateTime.of(2025, 6, 10, 10, 0),
            LocalDateTime.of(2025, 6, 10, 10, 20),
            null,
            null,
            null
        );

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"transportationMode\":\"WALK\""));
        assertTrue(responseBody.contains("\"distanceMeters\":2000"));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_nullTransportationMode_fails() throws Exception {
        TransportationCreateDto createDto = new TransportationCreateDto(
            null, // Invalid: null transportation mode
            "encodedPolylineData123",
            15000,
            1800,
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

        mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_emptyEncodedPolyline_fails() throws Exception {
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.DRIVE,
            "", // Invalid: empty encoded polyline
            15000,
            1800,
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

        mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_negativeDistance_fails() throws Exception {
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.DRIVE,
            "encodedPolylineData123",
            -1000, // Invalid: negative distance
            1800,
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

        mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_invalidDateTimeRange_fails() throws Exception {
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.DRIVE,
            "encodedPolylineData123",
            15000,
            1800,
            "Vienna, Austria",
            "Salzburg, Austria",
            new BigDecimal("45.50"),
            new BigDecimal("1.45"),
            GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 11, 30), // Invalid: departure after arrival
            LocalDateTime.of(2025, 6, 10, 9, 0),
            false,
            false,
            false
        );

        mockMvc.perform(post("/api/v1/trips/-1/transportations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTransportation_tripNotFound_fails() throws Exception {
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.DRIVE,
            "encodedPolylineData123",
            15000,
            1800,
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

        mockMvc.perform(post("/api/v1/trips/99999/transportations") // Non-existent trip ID
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isNotFound());
    }
}