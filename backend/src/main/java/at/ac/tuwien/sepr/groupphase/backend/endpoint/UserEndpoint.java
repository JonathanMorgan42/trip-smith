package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

// TODO: this class was solely created for testing access control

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

    @GetMapping(path = "/public", produces = "text/plain")
    @PermitAll
    public String publicData() {
        return "Public data";
    }

    @Secured("ROLE_USER")
    @GetMapping(path = "/me", produces = "text/plain")
    public String getUsername() {
        LOGGER.info("GET /api/v1/user/me");
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            return userService.findApplicationUserByEmail(email).getUsername();
        } catch (NotFoundException e) {
            LOGGER.error("User not found: {}", e.getMessage());
            throw new NotFoundException("User logged in but not found");
        }
    }
}
