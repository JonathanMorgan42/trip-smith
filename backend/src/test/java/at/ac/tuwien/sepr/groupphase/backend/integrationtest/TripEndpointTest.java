package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateRestDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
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

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
@ActiveProfiles({"test", "generateData"})
public class TripEndpointTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTrip_success() throws Exception {
        TripCreateDto tripCreateDto = new TripCreateDto("test", LocalDate.of(2222, 2, 22), LocalDate.of(2222, 2, 25));
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tripCreateDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"name\":\"test\""));
        assertTrue(responseBody.contains("\"startDate\":\"2222-02-22\""));
        assertTrue(responseBody.contains("\"endDate\":\"2222-02-25\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTrip_invalidDate() throws Exception {
        TripCreateDto tripCreateDto = new TripCreateDto("test", LocalDate.of(2222, 2, 22), LocalDate.of(2000, 2, 25));
        mockMvc.perform(post("/api/v1/trips")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tripCreateDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createTrip_invalidName() throws Exception {
        TripCreateDto tripCreateDto = new TripCreateDto("", LocalDate.of(2222, 2, 22), LocalDate.of(2222, 2, 25));
        mockMvc.perform(post("/api/v1/trips")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tripCreateDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getTripsByUser_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/my-trips"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"id\":-1"));
        assertTrue(responseBody.contains("\"name\":\"trip1\""));
        assertTrue(responseBody.contains("\"startDate\":\"2026-01-01\""));
        assertTrue(responseBody.contains("\"endDate\":\"2026-01-07\""));
        assertTrue(responseBody.contains("\"ownerName\":\"test1\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getTrip_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-1"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"id\":-1"));
        assertTrue(responseBody.contains("\"name\":\"trip1\""));
        assertTrue(responseBody.contains("\"startDate\":\"2026-01-01\""));
        assertTrue(responseBody.contains("\"endDate\":\"2026-01-07\""));
        assertTrue(responseBody.contains("\"ownerName\":\"test1\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getTrip_invalidId() throws Exception {
        mockMvc.perform(get("/api/v1/trips/0"))
            .andExpect(status().isNotFound())
            .andReturn();
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void deleteTrip_success() throws Exception {
        mockMvc.perform(delete("/api/v1/trips/-1"))
            .andExpect(status().isNoContent())
            .andReturn();
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void updateTrip_success() throws Exception {
        TripUpdateRestDto tripUpdateDto = new TripUpdateRestDto("afterTest", LocalDate.of(2222, 2, 22), LocalDate.of(2222, 2, 25));
        MvcResult mvcResult = mockMvc.perform(put("/api/v1/trips/-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tripUpdateDto)))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"name\":\"afterTest\""));
        assertTrue(responseBody.contains("\"ownerName\":\"test1\""));
        assertTrue(responseBody.contains("\"startDate\":\"2222-02-22\""));
        assertTrue(responseBody.contains("\"endDate\":\"2222-02-25\""));
        assertTrue(responseBody.contains("\"id\":-1"));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void updateTrip_idNotFound() throws Exception {
        TripUpdateRestDto tripUpdateDto = new TripUpdateRestDto("afterTest", LocalDate.of(2222, 2, 22), LocalDate.of(2222, 2, 25));
        mockMvc.perform(put("/api/v1/trips/0")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tripUpdateDto)))
            .andExpect(status().isNotFound())
            .andReturn();
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void updateTrip_malformedRequest() throws Exception {
        TripUpdateRestDto tripUpdateDto = new TripUpdateRestDto("afterTest", LocalDate.of(2222, 2, 22), null);
        mockMvc.perform(put("/api/v1/trips/-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tripUpdateDto)))
            .andExpect(status().isUnprocessableEntity())
            .andReturn();
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getLocations_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-1/locations"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        Location[] response = objectMapper.readValue(responseBody, Location[].class);

        // Assert correct tree structure
        assertEquals(LocationType.COUNTRY, response[0].getType());
        assertEquals(LocationType.CITY, response[0].getChildren().getFirst().getType());
        assertEquals(LocationType.PLACE, response[0].getChildren().getFirst().getChildren().getFirst().getType());

        assertEquals("test", response[0].getCountry());
        assertEquals("test", response[0].getChildren().getFirst().getCity());
        assertEquals("test", response[0].getChildren().getFirst().getChildren().getFirst().getFormattedAddress());
        assertEquals("1", response[0].getChildren().getFirst().getChildren().getFirst().getPostalCode());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getLocations_orphans_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-3/locations"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        Location[] response = objectMapper.readValue(responseBody, Location[].class);

        // Assert correct tree structure
        assertEquals(LocationType.COUNTRY, response[0].getType());
        assertEquals(LocationType.PLACE, response[0].getChildren().getFirst().getType());

        Location orphan = response[0].getChildren().getFirst();
        assertEquals("orphan", orphan.getFormattedAddress());
        assertEquals("1", orphan.getPostalCode());
        assertEquals(1, orphan.getLongitude());
        assertEquals(1, orphan.getLatitude());
        assertEquals(0, orphan.getChildren().size());

    }
}
