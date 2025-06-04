package at.ac.tuwien.sepr.groupphase.backend.exception;

import java.util.Collections;
import java.util.Map;

public class ConflictException extends RuntimeException {
    private final Map<String, String> conflicts;

    public ConflictException(String message, Map<String, String> conflicts) {
        super(message);
        this.conflicts = conflicts;
    }

    public Map<String, String> getConflicts() {
        return Collections.unmodifiableMap(conflicts);
    }
}
