package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;

public interface UserService {
    /**
     * Find an user based on the email address.
     *
     * @param username the email address
     * @return an application user
     * @throws NotFoundException if the user does not exist
     */
    User findUserByEmail(String username) throws NotFoundException;

    /**
     * Log in a user.
     *
     * @param userLoginDto login credentials
     * @return the JWT, if successful
     * @throws org.springframework.security.authentication.BadCredentialsException if credentials are bad
     */
    String login(UserLoginDto userLoginDto);

    /**
     * Register a user.
     *
     * @param userRegisterDto registration credentials
     * @return the JWT, if successful
     */
    String register(UserRegisterDto userRegisterDto);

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

}
