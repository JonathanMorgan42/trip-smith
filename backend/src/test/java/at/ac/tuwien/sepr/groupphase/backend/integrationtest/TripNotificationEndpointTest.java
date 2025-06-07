package at.ac.tuwien.sepr.groupphase.backend.integrationtest;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"test", "generateData"})
@Transactional
class TripNotificationEndpointTest {
    private final Long tripId = -1L;
    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    void subscribeToTrip_returnsSubscription() throws Exception {
        String responseContent = mockMvc.perform(get("/api/v1/trips/{tripId}/subscribe", tripId))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "text/event-stream")).andReturn().getResponse().getContentAsString();

        // Assert that the initial event message is present
        assertTrue(responseContent.contains("event:connected"));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    void subscribeToTrip_withNonExistentTrip_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/trips/-99/subscribe", tripId))
            .andExpect(status().isNotFound());
    }
}
