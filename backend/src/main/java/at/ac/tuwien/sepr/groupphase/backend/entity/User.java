package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;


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

    @Column(nullable = false, length = 128)
    private String name;

    @Column(unique = true, nullable = false, length = 128)
    private String email;

    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private AuthProvider authProvider;

    @ManyToMany(mappedBy = "participants", fetch = FetchType.EAGER)
    private Set<Trip> participatedTrips;

    @Column(name = "token", unique = true)
    private String token;

    @Column(name = "token_expiration")
    private LocalDateTime tokenExpiration;

    public User() {
    }

    public User(String name, String email, String passwordHash) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        participatedTrips = new HashSet<>();
    }

    public User(Long id, String name, String email, String passwordHash) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        participatedTrips = new HashSet<>();
    }

    @Override
    public String toString() {
        return "[id=%d, name=%s, email=%s, password=********, authProvider=********]".formatted(id, name, email);
    }
}
