package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteLockDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Note;
import at.ac.tuwien.sepr.groupphase.backend.entity.NoteLock;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.repository.NoteLockRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NoteRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.utils.UserBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
@ActiveProfiles({"test", "generateData"})
class NoteEndpointTest {
    @Autowired
    NoteRepository noteRepository;
    @Autowired
    NoteLockRepository noteLockRepository;
    @Autowired
    UserRepository userRepository;
    User user;
    Note note;
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        noteLockRepository.deleteAll();
        user = userRepository.findById(-1L).get();
        note = noteRepository.findById(-42L).get();
    }


    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    void isLockedForUser_returnsOkAndBody() throws Exception {
        // For this example, you may need to also add a NoteLock if your service logic expects one.

        mockMvc.perform(get("/api/v1/notes/{note}/isLocked", note.getId()))
            .andExpect(status().isOk())
            .andExpect(content().string("false")); // Adjust expected body as needed
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    void getIsLockedForUser_positive_true() throws Exception {
        // Add lock that is not expired and not by current user
        User otherUser = userRepository.findById(-2L).get();
        NoteLock lock = new NoteLock();
        lock.setNote(note);
        lock.setLockedBy(otherUser); // some other user
        lock.setCreatedAt(LocalDateTime.now().minusMinutes(10));
        lock.setExpiresAt(LocalDateTime.now().plusMinutes(30));
        note.setNoteLock(lock);
        note = noteRepository.save(note);

        mockMvc.perform(get("/api/v1/notes/" + note.getId() + "/isLocked"))
            .andExpect(status().isOk())
            .andExpect(content().string("true"));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    void getIsLockedForUser_notFound() throws Exception {
        mockMvc.perform(get("/api/v1/notes/9999/isLocked"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    void getLock_positive() throws Exception {
        NoteLock lock = new NoteLock();
        lock.setNote(note);
        lock.setLockedBy(user);
        lock.setCreatedAt(LocalDateTime.now());
        lock.setExpiresAt(LocalDateTime.now().plusHours(1));
        note.setNoteLock(lock);
        note = noteRepository.save(note);

        var result= mockMvc.perform(get("/api/v1/notes/" + note.getId() + "/lock"))
            .andExpect(status().isOk()).andReturn();

        String json = result.getResponse().getContentAsString();

        NoteLockDto dto = objectMapper.readValue(json, NoteLockDto.class);

        assertThat(dto.noteId()).isEqualTo(note.getId());
        assertThat(dto.lockedBy().id()).isEqualTo(user.getId());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    void getLock_notFound() throws Exception {
        mockMvc.perform(get("/api/v1/notes/" + note.getId() + "/lock"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    void postLock_positive() throws Exception {
        mockMvc.perform(post("/api/v1/notes/" + note.getId() + "/lock")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isCreated());
        // Optionally verify lock was created in DB
        assertThat(noteLockRepository.findAll()).hasSize(1);
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    void postLock_notFound() throws Exception {
        mockMvc.perform(post("/api/v1/notes/9999/lock")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    void postLock_conflict() throws Exception {
        // Add an active lock
        User otherUser = new User("new User", "abc@test.test", "pwd");
        otherUser = userRepository.save(otherUser);
        NoteLock lock = new NoteLock();
        lock.setNote(note);
        lock.setLockedBy(otherUser);
        lock.setCreatedAt(LocalDateTime.now());
        lock.setExpiresAt(LocalDateTime.now().plusHours(1));
        note.setNoteLock(lock);
        note = noteRepository.save(note);


        mockMvc.perform(post("/api/v1/notes/" + note.getId() + "/lock")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    void deleteLock_positive() throws Exception {
        // Add a lock by our user
        NoteLock lock = new NoteLock();
        lock.setNote(note);
        lock.setLockedBy(user);
        lock.setCreatedAt(LocalDateTime.now());
        lock.setExpiresAt(LocalDateTime.now().plusHours(1));

        note.setNoteLock(lock);
        note = noteRepository.save(note);

        mockMvc.perform(delete("/api/v1/notes/" + note.getId() + "/lock"))
            .andExpect(status().isNoContent());

        assertThat(noteLockRepository.findAll()).isEmpty();
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    void deleteLock_notFound() throws Exception {
        mockMvc.perform(delete("/api/v1/notes/9999/lock"))
            .andExpect(status().isNoContent());
    }
}
