package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class NoteLock {
    @Id
    @GeneratedValue
    long lockId;

    @OneToOne
    Note note;

    @ManyToOne
    User lockedBy;

    LocalDateTime createdAt;

    LocalDateTime expiresAt;
}
