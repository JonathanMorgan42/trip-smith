package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripUpdateRestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserInfoDto;
import com.fasterxml.jackson.core.type.TypeReference;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
        assertTrue(responseBody.contains("\"startDate\":\"2220-02-02\""));
        assertTrue(responseBody.contains("\"endDate\":\"2230-03-03\""));
        assertTrue(responseBody.contains("\"name\":\"test1\""));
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
        assertTrue(responseBody.contains("\"startDate\":\"2220-02-02\""));
        assertTrue(responseBody.contains("\"endDate\":\"2230-03-03\""));
        assertTrue(responseBody.contains("\"name\":\"test1\""));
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
        TripUpdateRestDto tripUpdateDto = new TripUpdateRestDto("afterTest", LocalDate.of(2200, 1, 1), LocalDate.of(2300, 12, 31));
        MvcResult mvcResult = mockMvc.perform(put("/api/v1/trips/-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tripUpdateDto)))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"name\":\"afterTest\""));
        assertTrue(responseBody.contains("\"startDate\":\"2200-01-01\""));
        assertTrue(responseBody.contains("\"endDate\":\"2300-12-31\""));
        assertTrue(responseBody.contains("\"id\":-1"));
        assertTrue(responseBody.contains("\"name\":\"test1\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void updateTrip_conflictWithContainedLocationDates_returnsConflict() throws Exception {
        TripUpdateRestDto tripUpdateDto = new TripUpdateRestDto("afterTest", LocalDate.of(2222, 1, 1), LocalDate.of(2222, 12, 31));
        MvcResult mvcResult = mockMvc.perform(put("/api/v1/trips/-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tripUpdateDto)))
            .andExpect(status().isConflict())
            .andReturn();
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
    public void getParticipantsOfTrip_asOwner_success() throws Exception {
        String response = mockMvc.perform(get("/api/v1/trips/-2/participants"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        ObjectMapper objectMapper = new ObjectMapper();
        List<UserInfoDto> users = objectMapper.readValue(response, new TypeReference<>() {
        });
        assertTrue(users.contains(new UserInfoDto(-2L, "test2", "test2@test.test")));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void deleteParticipantFromTrip_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-2/participants"))
            .andExpect(status().isOk())
            .andReturn();
        String responseBody = mvcResult.getResponse().getContentAsString();
        List<UserInfoDto> users = objectMapper.readValue(responseBody, new TypeReference<>() {
        });
        assertNotEquals(0, users.size());

        mockMvc.perform(delete("/api/v1/trips/-2/participants/-2"))
            .andExpect(status().isNoContent());

        mvcResult = mockMvc.perform(get("/api/v1/trips/-2/participants"))
            .andExpect(status().isOk())
            .andReturn();
        responseBody = mvcResult.getResponse().getContentAsString();
        users = objectMapper.readValue(responseBody, new TypeReference<>() {
        });
        assertEquals(0, users.size());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void deleteParticipantFromTrip_notAsOwner_returnsForbidden() throws Exception {
        mockMvc.perform(delete("/api/v1/trips/-2/participants/-2"))
            .andExpect(status().isForbidden())
            .andReturn();
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void deleteParticipantFromTrip_tripDoesNotExist_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/trips/0/participants/-2"))
            .andExpect(status().isNotFound())
            .andReturn();
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void deleteParticipantFromTrip_removeNonParticipatingUser_successWithoutChangingParticipants() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-2/participants"))
            .andExpect(status().isOk())
            .andReturn();
        String responseBody = mvcResult.getResponse().getContentAsString();
        List<UserInfoDto> users = objectMapper.readValue(responseBody, new TypeReference<>() {
        });
        assertEquals(1, users.size());

        mockMvc.perform(delete("/api/v1/trips/-2/participants/-1"))
            .andExpect(status().isNoContent());

        mvcResult = mockMvc.perform(get("/api/v1/trips/-2/participants"))
            .andExpect(status().isOk())
            .andReturn();
        responseBody = mvcResult.getResponse().getContentAsString();
        users = objectMapper.readValue(responseBody, new TypeReference<>() {
        });
        assertEquals(1, users.size());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void leaveTripAsParticipant_removeParticipatingUser_successResultingInNoAccessForUser() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-2/participants"))
            .andExpect(status().isOk())
            .andReturn();
        String responseBody = mvcResult.getResponse().getContentAsString();
        List<UserInfoDto> users = objectMapper.readValue(responseBody, new TypeReference<>() {
        });
        assertEquals(1, users.size());

        mockMvc.perform(delete("/api/v1/trips/-2/participants"))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/trips/-2/participants"))
            .andExpect(status().isForbidden())
            .andReturn();
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void leaveTripAsParticipant_tripDoesNotExist_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/trips/0/participants"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void leaveTripAsParticipant_leaveAsOwner_doesNotChangeEntities() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-2/participants"))
            .andExpect(status().isOk())
            .andReturn();
        String responseBody = mvcResult.getResponse().getContentAsString();
        List<UserInfoDto> users = objectMapper.readValue(responseBody, new TypeReference<>() {
        });
        assertEquals(1, users.size());

        mockMvc.perform(delete("/api/v1/trips/-2/participants"))
            .andExpect(status().isNoContent());

        mvcResult = mockMvc.perform(get("/api/v1/trips/-2/participants"))
            .andExpect(status().isOk())
            .andReturn();
        responseBody = mvcResult.getResponse().getContentAsString();
        users = objectMapper.readValue(responseBody, new TypeReference<>() {
        });
        assertEquals(1, users.size());
    }
}
