package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.dto.ApplicationUserRegisterDto;

/**
 * The UserRepositoryDao interface defines the contract for accessing and managing
 * application user data within the system's repository layer. It includes methods
 * for retrieving, validating, and creating application user entities.
 */
public interface UserRepositoryDao {
    /**
     * Retrieves an {@code ApplicationUser} entity from the repository based on the provided email.
     *
     * @param email the email address of the user to be retrieved
     * @return the {@code ApplicationUser} entity associated with the given email,
     *         or {@code null} if no user with the specified email exists
     */
    ApplicationUser getByEmail(String email);

    /**
     * Checks if a user with the specified username exists in the repository.
     *
     * @param username the username to check for existence
     * @return true if a user with the given username exists, false otherwise
     */
    boolean existsByUsername(String username);

    /**
     * Checks if a user exists in the repository with the specified email address.
     *
     * @param email the email address to check for existence
     * @return true if a user with the given email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Creates a new application user based on the provided registration data.
     *
     * @param applicationUserRegisterDto the data transfer object containing registration details
     * @return the newly created ApplicationUser entity
     */
    ApplicationUser createUser(ApplicationUserRegisterDto applicationUserRegisterDto);

    /**
     * Creates a new application user authenticated via an external OAuth2 provider.
     * This method should be used exclusively for users signing in through services like Google or GitHub.
     *
     * @param applicationUser the user entity containing OAuth2-authenticated user information (e.g., email, username)
     * @return the newly created ApplicationUser entity
     */
    ApplicationUser createOauth2User(ApplicationUser applicationUser);
}
