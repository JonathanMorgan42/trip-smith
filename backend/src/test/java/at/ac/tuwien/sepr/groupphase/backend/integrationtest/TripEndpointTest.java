package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateRestDto;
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

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"test", "generateData"})
public class TripEndpointTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles="USER", username="test1@test.test")
    public void tripEndpoint_updateTrip_success() throws Exception {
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
    @WithMockUser(roles="USER", username="test1@test.test")
    public void tripEndpoint_updateTrip_idNotFound() throws Exception {
        TripUpdateRestDto tripUpdateDto = new TripUpdateRestDto("afterTest", LocalDate.of(2222, 2, 22), LocalDate.of(2222, 2, 25));
        mockMvc.perform(put("/api/v1/trips/0")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tripUpdateDto)))
            .andExpect(status().isNotFound())
            .andReturn();
    }

    @Test
    @WithMockUser(roles="USER", username="test1@test.test")
    public void tripEndpoint_updateTrip_malformedRequest() throws Exception {
        TripUpdateRestDto tripUpdateDto = new TripUpdateRestDto("afterTest", LocalDate.of(2222, 2, 22), null);
        mockMvc.perform(put("/api/v1/trips/0")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tripUpdateDto)))
            .andExpect(status().isUnprocessableEntity())
            .andReturn();
    }
}
