package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.NoteLock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteLockRepository extends JpaRepository<NoteLock, Long> {
}
