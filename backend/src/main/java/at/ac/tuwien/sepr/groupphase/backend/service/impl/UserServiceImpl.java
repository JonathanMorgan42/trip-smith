package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserPasswordResetDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserPasswordResetRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.InvalidInviteTokenException;
import at.ac.tuwien.sepr.groupphase.backend.exception.InvalidPasswordResetTokenException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.UserMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Validated
public class UserServiceImpl implements UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final long EMAIL_RESET_TOKEN_EXPIRATION_TIME = 15;
    private final UserRepository userRepository;
    private final UserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenizer jwtTokenizer;
    private final UserMapper userMapper;

    @Value("${security.client.origin}")
    private String frontendBaseUrl;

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
    @Transactional
    public void initiatePasswordReset(@Valid UserPasswordResetRequestDto userPasswordResetRequestDto) {
        LOGGER.trace("initiatePasswordReset({})", userPasswordResetRequestDto);
        String email = userPasswordResetRequestDto.email();

        try {
            User user = getUserByEmail(email);
            String token = UUID.randomUUID().toString();
            while (userRepository.existsByToken(token)) {
                token = UUID.randomUUID().toString();
            }
            user.setToken(token);
            user.setTokenExpiration(LocalDateTime.now().plusMinutes(EMAIL_RESET_TOKEN_EXPIRATION_TIME));
            userRepository.save(user);

            String resetUrl = frontendBaseUrl + "/#/reset-password?token=" + token;
            LOGGER.info("Generated password reset URL: {}", resetUrl);
            // TODO: send email
        } catch (NotFoundException e) {
            LOGGER.debug("Password reset requested for non-existent email: {}", email);
        }
    }

    @Override
    @Transactional
    public void resetPassword(@Valid UserPasswordResetDto userPasswordResetDto) {
        LOGGER.trace("resetPassword()");
        String token = userPasswordResetDto.token();

        Optional<User> user = userRepository.findByToken(token);
        if (user.isEmpty() || user.get().getTokenExpiration().isBefore(LocalDateTime.now())) {
            throw new InvalidPasswordResetTokenException("There is no user (currently) associated with this token");
        }

        User resultingUser = user.get();
        resultingUser.setPasswordHash(passwordEncoder.encode(userPasswordResetDto.password()));
        resultingUser.setToken(null);
        resultingUser.setTokenExpiration(null);
        userRepository.save(resultingUser);
    }

    @Override
    public User getCurrentUser() {
        LOGGER.trace("getCurrentUser()");
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.getByEmail(email);
    }

}
