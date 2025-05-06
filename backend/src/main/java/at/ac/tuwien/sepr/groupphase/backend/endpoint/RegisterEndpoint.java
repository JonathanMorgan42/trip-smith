package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

/**
 * REST endpoint for user registration.
 */
@RestController
@PermitAll
@RequestMapping(value = "/api/v1/register")
public class RegisterEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    /**
     * Service layer dependency for handling user-related operations.
     */
    private final UserService userService;

    /**
     * Constructor for {@code RegisterEndpoint}.
     *
     * @param userService the {@link UserService} instance responsible for user-related business logic
     */
    public RegisterEndpoint(UserService userService) {
        this.userService = userService;
    }

    /**
     * Registers a new user using the provided registration data.
     *
     * @param userRegisterDto the registration data of the user
     * @return a plain text response containing a JWT if the registration is successful
     * @throws ConflictException if there is a conflict during the registration process
     */
    @PostMapping(produces = "text/plain")
    @PermitAll
    public String register(@RequestBody @Valid UserRegisterDto userRegisterDto) throws ConflictException {
        LOGGER.info("POST /api/v1/register body: [username={}, email={}, password=********]", userRegisterDto.username(), userRegisterDto.email());
        return userService.register(userRegisterDto);
    }
}
