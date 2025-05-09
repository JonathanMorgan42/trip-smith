package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.AuthProvider;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.UserMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.UserServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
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

    private ApplicationUser sampleApplicationUser;
    private UserRegisterDto sampleUserRegisterDto;

    @BeforeEach
    public void setUp() {
        sampleApplicationUser = new ApplicationUser("traveler", "traveler@tripsmith.com", "hashedPassword");
        sampleApplicationUser.setId(1L);
        sampleApplicationUser.setAuthProvider(AuthProvider.LOCAL);

        sampleUserRegisterDto = new UserRegisterDto("newuser", "newuser@example.com", "rawPassword123!");

        Mockito.when(passwordEncoder.encode(anyString())).thenReturn("aVeryStrongHashedPassword");

        Mockito.when(userMapper.toEntity(any(UserRegisterDto.class), anyString()))
            .thenAnswer(invocation -> {
                UserRegisterDto dto = invocation.getArgument(0);
                String hashedPassword = invocation.getArgument(1);
                ApplicationUser user = new ApplicationUser(dto.username(), dto.email(), hashedPassword);
                user.setAuthProvider(AuthProvider.LOCAL);
                return user;
            });
    }

    @Test
    public void findApplicationUserByEmail_whenUserExists_returnsUser() {
        Mockito.when(userRepository.getByEmail("traveler@tripsmith.com")).thenReturn(sampleApplicationUser);
        ApplicationUser result = userService.findApplicationUserByEmail("traveler@tripsmith.com");
        assertNotNull(result);
        assertEquals("traveler@tripsmith.com", result.getEmail());
    }

    @Test
    public void findApplicationUserByEmail_whenUserDoesNotExist_throwsNotFoundException() {
        Mockito.when(userRepository.getByEmail("nonexistent@email.com")).thenReturn(null);
        assertThrows(NotFoundException.class, () -> userService.findApplicationUserByEmail("nonexistent@email.com"));
    }

    @Test
    public void login_whenCredentialsAreValid_returnsAuthToken() {
        UserLoginDto userLoginDto = new UserLoginDto("traveler@tripsmith.com", "validPassword");

        Authentication successfulAuthentication = Mockito.mock(Authentication.class);
        List<GrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
        UserDetails userDetails = new User(userLoginDto.email(), "doesn'tMatterHere", authorities);

        Mockito.when(successfulAuthentication.getPrincipal()).thenReturn(userDetails);
        Mockito.when(successfulAuthentication.getAuthorities()).thenAnswer(invocation -> authorities); // thenAnswer ensures it's evaluated at call time
        Mockito.when(successfulAuthentication.isAuthenticated()).thenReturn(true); // Good practice

        Mockito.when(authenticationManager.authenticate(
            Mockito.argThat(token ->
                token instanceof UsernamePasswordAuthenticationToken &&
                    token.getName().equals(userLoginDto.email()) &&
                    token.getCredentials().toString().equals(userLoginDto.password())
            )
        )).thenReturn(successfulAuthentication);

        Mockito.when(jwtTokenizer.getAuthToken(userLoginDto.email(), List.of("ROLE_USER"))).thenReturn("mockAuthToken");

        String token = userService.login(userLoginDto);
        assertEquals("mockAuthToken", token);
    }

    @Test
    public void login_whenCredentialsAreInvalid_throwsBadCredentialsException() {
        UserLoginDto userLoginDto = new UserLoginDto("traveler@tripsmith.com", "invalidPassword");

        Mockito.when(authenticationManager.authenticate(
            Mockito.argThat(token ->
                token.getName().equals(userLoginDto.email()) &&
                    token.getCredentials().toString().equals(userLoginDto.password())
            )
        )).thenThrow(new BadCredentialsException("Mocked: Invalid credentials for test"));

        assertThrows(BadCredentialsException.class, () -> userService.login(userLoginDto));
    }

    @Test
    public void register_whenEmailAndUsernameAreUnique_returnsAuthToken() {
        Mockito.when(userRepository.existsByEmail(sampleUserRegisterDto.email())).thenReturn(false);
        Mockito.when(userRepository.existsByUsername(sampleUserRegisterDto.username())).thenReturn(false);

        ApplicationUser savedUser = new ApplicationUser(sampleUserRegisterDto.username(), sampleUserRegisterDto.email(), "aVeryStrongHashedPassword");
        savedUser.setId(2L);
        savedUser.setAuthProvider(AuthProvider.LOCAL);
        Mockito.when(userRepository.save(any(ApplicationUser.class))).thenReturn(savedUser);

        List<GrantedAuthority> authorities = AuthorityUtils.createAuthorityList("ROLE_USER");
        UserDetails userDetails = new User(savedUser.getEmail(), savedUser.getPassword(), authorities);
        Mockito.when(userDetailsService.loadUserByUsername(savedUser.getEmail())).thenReturn(userDetails);

        Mockito.when(jwtTokenizer.getAuthToken(savedUser.getEmail(), List.of("ROLE_USER"))).thenReturn("mockRegisterToken");

        String token = userService.register(sampleUserRegisterDto);

        assertEquals("mockRegisterToken", token);
        ArgumentCaptor<ApplicationUser> userCaptor = ArgumentCaptor.forClass(ApplicationUser.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("newuser", userCaptor.getValue().getUsername());
        assertEquals("aVeryStrongHashedPassword", userCaptor.getValue().getPassword());
        assertEquals(AuthProvider.LOCAL, userCaptor.getValue().getAuthProvider());
    }

    @Test
    public void register_whenEmailExists_throwsConflictException() {
        Mockito.when(userRepository.existsByEmail(sampleUserRegisterDto.email())).thenReturn(true);


        Mockito.when(userRepository.save(any(ApplicationUser.class)))
            .thenThrow(new org.springframework.dao.DataIntegrityViolationException("Simulated DB constraint violation"));
        Mockito.when(userRepository.existsByEmail(sampleUserRegisterDto.email())).thenReturn(true);


        ConflictException exception = assertThrows(ConflictException.class, () -> userService.register(sampleUserRegisterDto));
        assertTrue(exception.getConflicts().containsKey("email"));
        assertEquals("Email already exists", exception.getConflicts().get("email"));
    }

    @Test
    public void getCurrentUser_whenUserIsAuthenticated_returnsUser() {
        Authentication authentication = Mockito.mock(Authentication.class);
        Mockito.when(authentication.getName()).thenReturn(sampleApplicationUser.getEmail());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Mockito.when(userRepository.getByEmail(sampleApplicationUser.getEmail())).thenReturn(sampleApplicationUser);

        ApplicationUser currentUser = userService.getCurrentUser();

        assertNotNull(currentUser);
        assertEquals(sampleApplicationUser.getEmail(), currentUser.getEmail());

        SecurityContextHolder.clearContext();
    }

    @Test
    public void createOauthUser_savesUser() {
        ApplicationUser oauthUser = new ApplicationUser("oauthUser", "oauth@example.com", null);
        oauthUser.setAuthProvider(AuthProvider.GOOGLE);

        Mockito.when(userRepository.existsByEmail(oauthUser.getEmail())).thenReturn(false);
        Mockito.when(userRepository.save(any(ApplicationUser.class))).thenReturn(oauthUser);

        userService.createOauthUser(oauthUser);

        ArgumentCaptor<ApplicationUser> userCaptor = ArgumentCaptor.forClass(ApplicationUser.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("oauthUser", userCaptor.getValue().getUsername());
        assertEquals(AuthProvider.GOOGLE, userCaptor.getValue().getAuthProvider());
    }

    @Test
    public void createOauthUser_whenEmailExists_throwsConflictException() {
        ApplicationUser oauthUser = new ApplicationUser("oauthUser", "oauth@example.com", null);
        oauthUser.setAuthProvider(AuthProvider.GOOGLE);

        Mockito.when(userRepository.save(any(ApplicationUser.class)))
            .thenThrow(new org.springframework.dao.DataIntegrityViolationException("Simulated DB constraint violation for OAuth user"));
        Mockito.when(userRepository.existsByEmail(oauthUser.getEmail())).thenReturn(true);


        ConflictException exception = assertThrows(ConflictException.class, () -> userService.createOauthUser(oauthUser));
        assertTrue(exception.getConflicts().containsKey("email"));
        assertEquals("Email already exists", exception.getConflicts().get("email"));
    }
}