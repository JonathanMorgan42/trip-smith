package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.UserMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Validated
public class UserServiceImpl implements UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final UserRepository userRepository;
    private final UserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenizer jwtTokenizer;
    private final UserMapper userMapper;

    @Override
    public User getUserByEmail(String email) throws NotFoundException {
        LOGGER.trace("getUserByEmail({})", email);
        User user = userRepository.getByEmail(email);
        if (user != null) {
            return user;
        }

        LOGGER.debug("User with email address {} not found", email);
        throw new NotFoundException(String.format("Could not find the user with the email address %s", email));
    }

    @Override
    public String login(@Valid UserLoginDto userLoginDto) throws AuthenticationException {
        LOGGER.trace("login({})", userLoginDto);
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                userLoginDto.getEmail(),
                userLoginDto.getPassword()
            )
        );

        List<String> roles = authentication.getAuthorities()
            .stream()
            .map(GrantedAuthority::getAuthority)
            .toList();

        return jwtTokenizer.getAuthToken(
            ((UserDetails) authentication.getPrincipal()).getUsername(),
            roles
        );
    }

    private User registerUser(User user) throws ConflictException {
        LOGGER.trace("registerUser({})", user);
        if (userRepository.existsByEmail(user.getEmail())) {
            LOGGER.debug("User with email address {} already exists", user.getEmail());
            throw new ConflictException("Registration failed", Map.of("email", "Email already exists"));
        }

        return userRepository.save(user);
    }

    @Override
    public String register(@Valid UserRegisterDto userRegisterDto) throws ConflictException {
        LOGGER.trace("register({})", userRegisterDto);

        User user = userMapper.toEntity(
            userRegisterDto,
            passwordEncoder.encode(userRegisterDto.getPassword())
        );

        String email = registerUser(user).getEmail();

        List<String> roles = userDetailsService.loadUserByUsername(email)
            .getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .toList();

        return jwtTokenizer.getAuthToken(email, roles);
    }

    @Override
    public void createOauthUser(User user) {
        LOGGER.trace("createOauthUser(email={})", user.getEmail());
        registerUser(user);
    }

    @Override
    public User getCurrentUser() {
        LOGGER.trace("getCurrentUser()");
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.getByEmail(email);
    }
}
