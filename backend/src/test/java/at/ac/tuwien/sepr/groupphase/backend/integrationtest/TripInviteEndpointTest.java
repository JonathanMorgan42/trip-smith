package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripInviteTokenDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.annotation.DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"test", "generateData"})
@DirtiesContext(classMode = BEFORE_EACH_TEST_METHOD)
@Transactional
public class TripInviteEndpointTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createInviteToken_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/-1/token"))
            .andExpect(status().isOk())
            .andReturn();
        String responseBody = mvcResult.getResponse().getContentAsString();
        TripInviteTokenDto res = objectMapper.readValue(responseBody, TripInviteTokenDto.class);
        assertNotNull(res.token());
        assertNotNull(res.validUntil());
        assertDoesNotThrow(() -> UUID.fromString(res.token()));
        assertTrue(res.validUntil().isAfter(LocalDateTime.now()));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void createInviteToken_userIsNotOwner_returnsForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/trips/-2/token"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void createInviteToken_userIsParticipant_returnsForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/trips/-1/token"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void createInviteToken_tripDoesNotExist_returnsNotFound() throws Exception {
        mockMvc.perform(post("/api/v1/trips/0/token"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getInviteToken_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-1/token"))
            .andExpect(status().isOk())
            .andReturn();
        String responseBody = mvcResult.getResponse().getContentAsString();
        TripInviteTokenDto res = objectMapper.readValue(responseBody, TripInviteTokenDto.class);
        assertNotNull(res.token());
        assertNotNull(res.validUntil());
        assertDoesNotThrow(() -> UUID.fromString(res.token()));
        assertEquals("9f2edc38-0a58-4e67-86c1-21c29bd0804f", res.token());
        assertEquals(LocalDateTime.of(2026, 1, 1, 10, 10, 10), res.validUntil());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void getInviteToken_userIsNotOwner_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/trips/-2/token"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void getInviteToken_userIsParticipant_returnsForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/trips/-1/token"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getInviteToken_tokenIsExpired_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/trips/-2/token"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getInviteToken_tripDoesNotExist_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/trips/0/token"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getInviteToken_tripHasNoToken_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/trips/-3/token"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void processInviteToken_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/invite/9f2edc38-0a58-4e67-86c1-21c29bd0804f"))
            .andExpect(status().isOk())
            .andReturn();
        String responseBody = mvcResult.getResponse().getContentAsString();
        Long res = objectMapper.readValue(responseBody, Long.class);
        assertNotNull(res);
        assertEquals(-1L, res);

        mvcResult = mockMvc.perform(get("/api/v1/trips/my-trips"))
            .andExpect(status().isOk())
            .andReturn();

        responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"id\":-1"));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test3@test.test")
    public void processInviteToken_tokenIsExpired_returnsNotFound() throws Exception {
        mockMvc.perform(post("/api/v1/trips/invite/9f2edc38-0a58-4e67-86c1-21c29bd0804g"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test3@test.test")
    public void processInviteToken_tokenDoesNotExist_returnsNotFound() throws Exception {
        mockMvc.perform(post("/api/v1/trips/invite/9f2edc38-0a58-4e67-86c1-21c29bd080ee"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void processInviteToken_userIsOwner_doesNotChangeTrip() throws Exception {
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/invite/9f2edc38-0a58-4e67-86c1-21c29bd0804f"))
            .andExpect(status().isOk())
            .andReturn();
        String responseBody = mvcResult.getResponse().getContentAsString();
        Long res = objectMapper.readValue(responseBody, Long.class);
        assertNotNull(res);
        assertEquals(-1L, res);

        mvcResult = mockMvc.perform(get("/api/v1/trips/my-trips"))
            .andExpect(status().isOk())
            .andReturn();

        responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"id\":-1"));
    }
}
