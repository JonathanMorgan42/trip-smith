package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.repository.query.Param;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

/**
 * REST endpoint for user.
 */
@RestController
@RequestMapping(value = "/api/v1/user")
@RequiredArgsConstructor
public class UserEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final UserService userService;

    @PostMapping(path = "/login", produces = "text/plain")
    @PermitAll
    public String login(@RequestBody UserLoginDto userLoginDto) throws BadCredentialsException {
        LOGGER.info("POST /api/v1/user/login body: {}", userLoginDto);
        try {
            return userService.login(userLoginDto);
        } catch (ValidationException e) {
            throw new BadCredentialsException("Invalid credentials: " + e.getMessage());
        }
    }

    @PostMapping(path = "/register", produces = "text/plain")
    @PermitAll
    public String register(@RequestBody UserRegisterDto userRegisterDto) throws ConflictException {
        LOGGER.info("POST /api/v1/user/register body: {}", userRegisterDto);
        return userService.register(userRegisterDto);
    }

    @GetMapping(path = "/exists", produces = "text/plain")
    @PermitAll
    public String exists(@RequestParam(value = "email") String email) {
        LOGGER.info("GET /api/v1/user/exists email: {}", email);
        return userService.getUserByEmail(email) != null ? "1" : "0";
    }

    @GetMapping(path = "/me", produces = "text/plain")
    @Secured("ROLE_USER")
    public String getName() {
        LOGGER.info("GET /api/v1/user/me");
        return userService.getCurrentUser().getName();
    }
}
