package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for performing CRUD operations and custom queries related
 * to the ApplicationUser entity. Extends JpaRepository to provide built-in methods
 * for entity management.
 */
public interface UserRepository extends JpaRepository<ApplicationUser, Long> {
    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    ApplicationUser getByEmail(String email);
}
