package at.ac.tuwien.sepr.groupphase.backend.exception;

import java.util.Collections;
import java.util.Map;

/**
 * A runtime exception that represents a conflict during application execution.
 */
public class ConflictException extends RuntimeException {
    /**
     * A map representing the conflicts that caused the exception.
     * The key represents the identifier or context where the conflict occurred,
     * and the value provides additional details or descriptions of the specific conflict.
     */
    private final Map<String, String> conflicts;

    /**
     * Constructs a new ConflictException with the specified detail message and conflicts map.
     *
     * @param message   The detail message, which provides more context about the exception.
     * @param conflicts A map representing the conflicts that caused the exception.
     *                  The keys indicate the specific identifiers or contexts of the conflicts,
     *                  and the values provide additional details or descriptions of those conflicts.
     */
    public ConflictException(String message, Map<String, String> conflicts) {
        super(message);
        this.conflicts = conflicts;
    }

    /**
     * Retrieves an unmodifiable view of the conflict map associated with this exception.
     * The key represents the identifier or context where the conflict occurred,
     * and the value provides additional details or descriptions of the specific conflict.
     *
     * @return An unmodifiable map of conflicts.
     */
    public Map<String, String> getConflicts() {
        return Collections.unmodifiableMap(conflicts);
    }
}
