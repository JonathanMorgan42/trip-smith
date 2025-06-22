package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
@ActiveProfiles({"test", "generateData"})
public class LocationNoteEndpointTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createNoteForLocation_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(put("/api/v1/locations/-1/note")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new NoteDto(1L, "This is a test-note"))))
            .andExpect(status().isOk())
            .andReturn();
        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"content\":\"This is a test-note\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void createNoteForLocation_wrongUser_failure() throws Exception {
        mockMvc.perform(put("/api/v1/locations/-1/note")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new NoteDto(1L, "This is a test-message"))))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createNoteForLocation_invalidMessage_failure() throws Exception {
        mockMvc.perform(put("/api/v1/locations/-1/note")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new NoteDto(1L, "This is a test-message".repeat(1000)))))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getNoteOfLocation_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/locations/-1/note"))
            .andExpect(status().isOk())
            .andReturn();
        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"content\":\"This is a note for testing purposes\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getNoteOfLocation_invalidID_failure() throws Exception {
        mockMvc.perform(get("/api/v1/locations/0/note"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test2@test.test")
    public void getNoteOfLocation_accessDenied_failure() throws Exception {
        mockMvc.perform(get("/api/v1/locations/-1/note"))
            .andExpect(status().isForbidden());
    }
}
