package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NoteLock {
    @Id
    @GeneratedValue
    long lockId;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "note_id", unique = true)
    @NotNull
    Note note;

    @NotNull
    @ManyToOne
    User lockedBy;

    @NotNull
    LocalDateTime createdAt;

    @NotNull
    LocalDateTime expiresAt;


    public NoteLock(Note note, User lockedBy, LocalDateTime createdAt, LocalDateTime expiresAt) {
        this.note = note;
        this.lockedBy = lockedBy;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }
}
