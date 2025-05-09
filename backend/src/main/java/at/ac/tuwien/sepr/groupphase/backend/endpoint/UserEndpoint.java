package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

/**
 * REST endpoint for user.
 */
@RestController
@RequestMapping(value = "/api/v1/user")
public class UserEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final UserService userService;

    public UserEndpoint(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(path = "/login", produces = "text/plain")
    @PermitAll
    public String login(@RequestBody UserLoginDto userLoginDto) throws BadCredentialsException {
        LOGGER.info("POST /api/v1/user/login body: [email={}, password=********]", userLoginDto.email());
        try {
            return userService.login(userLoginDto);
        } catch (ValidationException e) {
            throw new BadCredentialsException("Invalid credentials: " + e.getMessage());
        }
    }

    @PostMapping(path = "/register", produces = "text/plain")
    @PermitAll
    public String register(@RequestBody UserRegisterDto userRegisterDto) throws ConflictException {
        LOGGER.info("POST /api/v1/user/register body: [username={}, email={}, password=********]", userRegisterDto.username(), userRegisterDto.email());
        return userService.register(userRegisterDto);
    }

    // TODO: used for testing, non logged in users should be able to access
    @GetMapping(path = "/public", produces = "text/plain")
    @PermitAll
    public String publicData() {
        return "Public data";
    }


    @Secured("ROLE_USER")
    @GetMapping(path = "/me", produces = "text/plain")
    public String getUsername() {
        LOGGER.info("GET /api/v1/user/me");
        return userService.getCurrentUser().getUsername();
    }
}
