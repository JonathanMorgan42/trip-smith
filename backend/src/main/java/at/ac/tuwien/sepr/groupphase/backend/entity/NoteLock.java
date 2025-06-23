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
    private long lockId;

    @OneToOne(mappedBy = "noteLock")
    private Note note;

    @NotNull
    @ManyToOne(cascade = CascadeType.DETACH)
    private User lockedBy;

    @NotNull
    private LocalDateTime createdAt;

    @NotNull
    private LocalDateTime expiresAt;


    public NoteLock(Note note, User lockedBy, LocalDateTime createdAt, LocalDateTime expiresAt) {
        this.note = note;
        this.lockedBy = lockedBy;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }
}
