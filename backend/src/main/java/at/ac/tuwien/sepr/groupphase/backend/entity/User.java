package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;


/**
 * Represents a user entity with fields for user identification.
 */
@Entity
@Table(name = "users")
@Getter()
@Setter()
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String name;

    @Column(unique = true, nullable = false, length = 64)
    private String email;

    /**
     * The password hash of the user
     */
    private String password;

    @Enumerated(EnumType.STRING)
    private AuthProvider authProvider;

    public User() {
    }

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    @Override
    public String toString() {
        return "[id=%d, name=%s, email=%s, password=********, authProvider=********]".formatted(id, name, email);
    }
}
