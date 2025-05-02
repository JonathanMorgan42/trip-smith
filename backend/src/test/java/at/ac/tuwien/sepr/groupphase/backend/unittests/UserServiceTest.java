package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.CustomUserDetailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtTokenizer jwtTokenizer;

    @InjectMocks
    CustomUserDetailService userService;


    @Test
    public void UserService_loadUserByUsername_success() {
        ApplicationUser applicationUser = new ApplicationUser("admin", "abc", true);
        Mockito.when(userRepository.findUserByEmail("admin")).thenReturn(applicationUser);


        UserDetails result = userService.loadUserByUsername("admin");
        assertEquals("admin", result.getUsername());
        assertEquals("abc", result.getPassword());
        assertTrue(AuthorityUtils.authorityListToSet(result.getAuthorities()).contains("ROLE_ADMIN"));
        assertTrue(AuthorityUtils.authorityListToSet(result.getAuthorities()).contains("ROLE_USER"));
    }

    @Test
    public void UserService_loadUserByUsername_failure() {
        Mockito.when(userRepository.findUserByEmail("admin")).thenReturn(null);

        assertThrows(UsernameNotFoundException.class, () -> userService.loadUserByUsername("admin"));
    }

    @Test
    public void UserService_login_success() {
        ApplicationUser applicationUser = new ApplicationUser("admin", "abc", true);
        Mockito.when(userRepository.findUserByEmail("admin")).thenReturn(applicationUser);
        UserLoginDto userLoginDto = new UserLoginDto();
        userLoginDto.setEmail("admin");
        userLoginDto.setPassword("abc");
        Mockito.when(passwordEncoder.matches(userLoginDto.getPassword(), applicationUser.getPassword())).thenReturn(true);
        Mockito.when(jwtTokenizer.getAuthToken("admin", List.of("ROLE_ADMIN", "ROLE_USER"))).thenReturn("authtoken");

        assertEquals("authtoken", userService.login(userLoginDto));
    }

    @Test
    public void UserService_login_failure() {
        ApplicationUser applicationUser = new ApplicationUser("admin", "abc", true);
        Mockito.when(userRepository.findUserByEmail("admin")).thenReturn(applicationUser);
        UserLoginDto userLoginDto = new UserLoginDto();
        userLoginDto.setEmail("admin");
        userLoginDto.setPassword("abc");
        Mockito.when(passwordEncoder.matches(userLoginDto.getPassword(), applicationUser.getPassword())).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> userService.login(userLoginDto));
    }

}
