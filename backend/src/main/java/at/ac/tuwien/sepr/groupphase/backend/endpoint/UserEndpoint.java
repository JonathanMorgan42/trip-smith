package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserPasswordResetDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserPasswordResetRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import net.minidev.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.authentication.BadCredentialsException;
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
@RequiredArgsConstructor
public class UserEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final UserService userService;

    @PostMapping(path = "/login")
    @PermitAll
    public JSONObject login(@RequestBody UserLoginDto userLoginDto) throws BadCredentialsException {
        LOGGER.info("POST /api/v1/user/login body: {}", userLoginDto);
        var json = new JSONObject();
        try {
            json.put("token", userService.login(userLoginDto));
        } catch (ValidationException e) {
            throw new BadCredentialsException("Invalid credentials: " + e.getMessage());
        }
        return json;
    }

    @PostMapping(path = "/register")
    @PermitAll
    public JSONObject register(@RequestBody UserRegisterDto userRegisterDto) throws ConflictException {
        LOGGER.info("POST /api/v1/user/register body: {}", userRegisterDto);
        var json = new JSONObject();
        json.put("token", userService.register(userRegisterDto));
        return json;
    }

    @GetMapping(path = "/me", produces = "text/plain")
    @Secured("ROLE_USER")
    public String getName() {
        LOGGER.info("GET /api/v1/user/me");
        return userService.getCurrentUser().getName();
    }

    @PostMapping(path = "/password-reset-request")
    @PermitAll
    public JSONObject passwordResetRequest(@RequestBody UserPasswordResetRequestDto userPasswordResetRequestDto) {
        LOGGER.info("POST /api/v1/user/password-reset-request body: {}", userPasswordResetRequestDto);
        var json = new JSONObject();
        json.put("message", "If an account with that email exists, a password reset link has been sent.");
        try {
            userService.initiatePasswordReset(userPasswordResetRequestDto);
        } catch (Exception e) {
            LOGGER.info("Password reset request processing failed for email: {}", userPasswordResetRequestDto.email());
        }
        return json;
    }

    @PostMapping(path = "/password-reset")
    @PermitAll
    public JSONObject resetPassword(@RequestBody UserPasswordResetDto userPasswordResetDto) {
        LOGGER.info("POST /api/v1/user/password-reset");
        userService.resetPassword(userPasswordResetDto);
        var json = new JSONObject();
        json.put("message", "Password has been reset successfully.");
        return json;
    }
}
