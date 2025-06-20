package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.repository.NoteLockRepository;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class NoteLockCleanupService {
    private final NoteLockRepository noteLockRepository;

    public NoteLockCleanupService(NoteLockRepository noteLockRepository) {
        this.noteLockRepository = noteLockRepository;
    }

    /**
     * Periodically cleans up expired locks.
     **/
    @Scheduled(fixedRate = 60 * 60 * 1000)
    @Transactional
    public void cleanupExpiredLocks() {
        LocalDateTime now = LocalDateTime.now();
        noteLockRepository.deleteByExpiresAtBefore(now);
    }
}

