package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteCreateDto;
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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
@ActiveProfiles({"test", "generateData"})
public class NoteEndpointTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createNoteForTrip_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/notes/trip/-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new NoteCreateDto("This is a test-message"))))
            .andExpect(status().isCreated())
            .andReturn();
        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"id\":-1"));
        assertTrue(responseBody.contains("\"content\":\"This is a test-message\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void createNoteForTrip_wrongUser_failure() throws Exception {
        mockMvc.perform(post("/api/v1/notes/trip/-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new NoteCreateDto("This is a test-message"))))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createNoteForTrip_invalidMessage_failure() throws Exception {
        mockMvc.perform(post("/api/v1/notes/trip/-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new NoteCreateDto("This is a test-message".repeat(1000)))))
            .andExpect(status().isUnprocessableEntity());
    }
}
