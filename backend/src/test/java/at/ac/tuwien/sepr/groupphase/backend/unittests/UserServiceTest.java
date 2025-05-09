package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.UserMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenizer jwtTokenizer;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    public void setUp() {
        Mockito.when(passwordEncoder.encode("password")).thenReturn("hashedPassword");
    }

    @Test
    public void UserService_loadUserByEmail_success() {
        ApplicationUser applicationUser = new ApplicationUser("traveler", "traveler@tripsmith.com", "superSecret123!");
        Mockito.when(userRepository.getByEmail("traveler@tripsmith.com")).thenReturn(applicationUser);

        ApplicationUser result = userService.findApplicationUserByEmail("traveler@tripsmith.com");
        assertEquals("traveler", result.getUsername());
        assertEquals("traveler@tripsmith.com", result.getEmail());
        assertEquals("superSecret123!", result.getPassword());
    }

    @Test
    public void UserService_loadUserByUsername_failure() {
        Mockito.when(userRepository.getByEmail("traveler")).thenReturn(null);

        assertThrows(NotFoundException.class, () -> userService.findApplicationUserByEmail("traveler"));
    }

    @Test
    public void UserService_login_success() {
        ApplicationUser applicationUser = new ApplicationUser("traveler", "traveler@tripsmith.com", "superSecret123!");

        Mockito.when(userRepository.getByEmail("traveler@tripsmith.com")).thenReturn(applicationUser);
        UserLoginDto userLoginDto = new UserLoginDto("traveler", "superSecret123!");

        Mockito.when(passwordEncoder.matches(userLoginDto.password(), applicationUser.getPassword())).thenReturn(true);
        Mockito.when(jwtTokenizer.getAuthToken("traveler", List.of("ROLE_USER"))).thenReturn("authtoken");

        assertEquals("authtoken", userService.login(userLoginDto));
    }

    @Test
    public void UserService_login_failure() {
        ApplicationUser applicationUser = new ApplicationUser("traveler", "traveler@tripsmith.com", "superSecret123!");

        Mockito.when(userRepository.getByEmail("traveler@tripsmith.com")).thenReturn(applicationUser);
        UserLoginDto userLoginDto = new UserLoginDto("traveler", "superDuperSecret123!");

        Mockito.when(passwordEncoder.matches(userLoginDto.password(), applicationUser.getPassword())).thenReturn(true);
        Mockito.when(jwtTokenizer.getAuthToken("traveler", List.of("ROLE_USER"))).thenReturn("authtoken");

        assertThrows(BadCredentialsException.class, () -> userService.login(userLoginDto));
    }
}
