package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserEndpointTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        public UserService userService() {
            return Mockito.mock(UserService.class);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    private final UserLoginDto userLoginDto = new UserLoginDto("test@example.com", "password123");
    private final UserRegisterDto userRegisterDto = new UserRegisterDto("testuser", "test@example.com", "Password123!");



    @Test
    public void login_whenValidCredentials_returnsTokenAndOk() throws Exception {
        given(userService.login(any(UserLoginDto.class))).willReturn("mockGeneratedToken");

        mockMvc.perform(post("/api/v1/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userLoginDto)))
            .andExpect(status().isOk())
            .andExpect(content().string("mockGeneratedToken"));
    }

    @Test
    public void login_whenInvalidCredentials_returnsUnauthorized() throws Exception {
        given(userService.login(any(UserLoginDto.class))).willThrow(new BadCredentialsException("Invalid credentials"));

        mockMvc.perform(post("/api/v1/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userLoginDto)))
            .andExpect(status().isUnauthorized());
    }

    @Test
    public void register_whenValidData_returnsTokenAndOk() throws Exception {
        given(userService.register(any(UserRegisterDto.class))).willReturn("mockGeneratedTokenForRegister");

        mockMvc.perform(post("/api/v1/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userRegisterDto)))
            .andExpect(status().isOk())
            .andExpect(content().string("mockGeneratedTokenForRegister"));
    }

    @Test
    public void register_whenEmailExists_returnsConflict() throws Exception {
        Map<String, String> conflicts = Map.of("email", "Email already exists");
        given(userService.register(any(UserRegisterDto.class))).willThrow(new ConflictException("Registration failed", conflicts));

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userRegisterDto)))
            .andExpect(status().isConflict())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"email\":\"Email already exists\""));
    }

    @Test
    public void publicData_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/user/public"))
            .andExpect(status().isOk())
            .andExpect(content().string("Public data"));
    }

    @Test
    @WithMockUser(username = "testuser@example.com", roles = {"USER"})
    public void getUsername_whenUserAuthenticated_returnsUsernameAndOk() throws Exception {
        ApplicationUser mockAppUser = new ApplicationUser();
        mockAppUser.setUsername("testuserFromService");
        given(userService.getCurrentUser()).willReturn(mockAppUser);

        mockMvc.perform(get("/api/v1/user/me")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().string("testuserFromService"));
    }

    @Test
    public void getUsername_whenUserNotAuthenticated_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/user/me")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }
}