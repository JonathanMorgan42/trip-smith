package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserPasswordResetDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserPasswordResetRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import jakarta.validation.Valid;

public interface UserService {
    /**
     * Find an user based on the email address.
     *
     * @param email the email address
     * @return an application user
     * @throws NotFoundException if the user does not exist
     */
    User getUserByEmail(String email) throws NotFoundException;

    /**
     * Log in a user.
     *
     * @param userLoginDto login credentials
     * @return the JWT, if successful
     * @throws org.springframework.security.authentication.BadCredentialsException if credentials are bad
     */
    String login(@Valid UserLoginDto userLoginDto);

    /**
     * Register a user.
     *
     * @param userRegisterDto registration credentials
     * @return the JWT, if successful
     */
    String register(@Valid UserRegisterDto userRegisterDto);

    /**
     * Gets the currently logged-in user.
     *
     * @return The current user that is logged in.
     */
    User getCurrentUser();

    /**
     * Creates a new user who has authenticated via an OAuth2 provider.
     *
     * @param userToCreate The User entity pre-filled with details from OAuth provider.
     */
    void createOauthUser(User userToCreate);

    /**
     * Initiates a password reset process for the given email address.
     * Generates a reset token and sends it to the user's email if the account exists.
     * This method will not throw an exception if the email doesn't exist (for security reasons).
     *
     * @param userPasswordResetRequestDto the DTO containing the email address for password reset
     * @throws jakarta.validation.ValidationException if email format is invalid
     */
    void initiatePasswordReset(@Valid UserPasswordResetRequestDto userPasswordResetRequestDto);

    /**
     * Resets a user's password using a valid reset token.
     * Validates the token, checks expiration, and updates the user's password.
     *
     * @param userPasswordResetDto the DTO containing the reset token and new password
     * @throws org.springframework.security.authentication.BadCredentialsException if token is invalid or expired
     * @throws jakarta.validation.ValidationException                              if password doesn't meet requirements
     */
    void resetPassword(@Valid UserPasswordResetDto userPasswordResetDto);
}
