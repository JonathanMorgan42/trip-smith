package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping(value = "/api/v1/authentication")
public class LoginEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final UserService userService;

    public LoginEndpoint(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(produces = "text/plain")
    @PermitAll
    public String login(@RequestBody UserLoginDto userLoginDto) throws BadCredentialsException {
        LOGGER.info("POST /api/v1/register body: [email={}, password=********]", userLoginDto.email());

        try {
            return userService.login(userLoginDto);
        } catch (AuthenticationException e) {
            LOGGER.debug("Authentication failed for user with email {}: {}", userLoginDto.email(), e.getMessage());
            throw new BadCredentialsException("Invalid credentials");
        }
    }
}
