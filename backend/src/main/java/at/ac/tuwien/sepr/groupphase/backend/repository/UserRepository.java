package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository interface for performing CRUD operations and custom queries related
 * to the User entity. Extends JpaRepository to provide built-in methods
 * for entity management.
 */
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);

    User getByEmail(String email);

    boolean existsByToken(String token);

    Optional<User> findByToken(String token);
}
