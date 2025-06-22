package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.NoteLock;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface NoteLockRepository extends JpaRepository<NoteLock, Long> {
    boolean existsByNoteIdAndLockedByNotAndExpiresAtAfter(Long noteId, User user, LocalDateTime cutoff);

    boolean existsByNoteIdAndExpiresAtAfter(Long noteId, LocalDateTime cutoff);

    void deleteByExpiresAtBefore(LocalDateTime cutoff);

    Optional<NoteLock> findNoteLockByNoteId(Long noteId);

    boolean existsByNoteIdAndLockedBy(Long noteId, User user);

    void deleteByNoteId(long noteId);
}
