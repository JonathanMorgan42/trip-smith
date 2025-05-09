package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.AuthProvider;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.UserMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.FatalBeanException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final UserRepository userRepository;
    private final UserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenizer jwtTokenizer;
    private final UserMapper userMapper;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, UserDetailsService userDetailsService, AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder, JwtTokenizer jwtTokenizer, UserMapper userMapper) {
        this.userRepository = userRepository;
    public UserServiceImpl(UserRepositoryDao userRepositoryDao, UserDetailsServiceImpl userDetailsService, @Lazy AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder, JwtTokenizer jwtTokenizer, UserMapper userMapper,
                           Validator validator) {
        this.userRepositoryDao = userRepositoryDao;
        this.userDetailsService = userDetailsService;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenizer = jwtTokenizer;
        this.userMapper = userMapper;
        this.validator = validator;
    }

    @Override
    public ApplicationUser findApplicationUserByEmail(String email) throws NotFoundException {
        LOGGER.debug("findApplicationUserByEmail({})", email);
        ApplicationUser applicationUser = userRepository.getByEmail(email);
        if (applicationUser != null) {
            return applicationUser;
        }

        LOGGER.debug("User with email address {} not found", email);
        throw new NotFoundException(String.format("Could not find the user with the email address %s", email));
    }

    @Override
    public String login(@Valid UserLoginDto userLoginDto) throws AuthenticationException {
    public String login(UserLoginDto userLoginDto) throws AuthenticationException {
        var validations = validator.validate(userLoginDto);

        if (!validations.isEmpty()) {
            LOGGER.debug("Invalid login request with email {}", userLoginDto.email());
            throw new BadCredentialsException("Invalid login credentials: Validation failed");
        }

        ApplicationUser applicationUser = userRepositoryDao.getByEmail(userLoginDto.email());
        if (applicationUser == null) {
            LOGGER.debug("Login attempt failed: email not found {}", userLoginDto.email());
            throw new BadCredentialsException("Invalid login credentials");
        }
        if (applicationUser.getAuthProvider() != AuthProvider.LOCAL) {
            LOGGER.debug("Login attempt failed: wrong provider for {}", userLoginDto.email());
            throw new BadCredentialsException("Invalid login provider");
        }

        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                userLoginDto.email(),
                userLoginDto.password()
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

    @Override
    public String register(@Valid UserRegisterDto userRegisterDto) throws ConflictException {
        String email;
        try {
            email = userRepository.save(userMapper.toEntity(
                userRegisterDto,
                passwordEncoder.encode(userRegisterDto.password())
            )).getEmail();
        } catch (DataIntegrityViolationException e) {
            // if a conflict occurred during insertion to the database: check if it was due to email first
            if (userRepository.existsByEmail(userRegisterDto.email())) {
                LOGGER.debug("User creation failed: Email already exists");
                throw new ConflictException("Registration failed due to constraint validation", Map.of("email", "Email already exists"));
            }

            throw new FatalBeanException("Unexpected conflict during user registration", e);
        }

        List<String> roles = userDetailsService.loadUserByUsername(email)
            .getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .toList();

        return jwtTokenizer.getAuthToken(email, roles);
    }

    @Override
    public ApplicationUser getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.getByEmail(email);
    }


    @Override
    public void createOauthUser(ApplicationUser applicationUser) {
        try {
            userRepositoryDao.createOauth2User(applicationUser);
        } catch (ConflictException | DataIntegrityViolationException e) {
            LOGGER.error("UserServiceImpl: Conflict or Data Integrity issue for {}: {}", applicationUser.getEmail(), e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            LOGGER.error("UserServiceImpl: Unexpected exception during createOAuthUser for {}: {}", applicationUser.getEmail(), e.getMessage(), e);
            throw e;
        }
    }
}
