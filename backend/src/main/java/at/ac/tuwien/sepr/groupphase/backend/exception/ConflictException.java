package at.ac.tuwien.sepr.groupphase.backend.exception;

import java.util.Collections;
import java.util.Map;

/**
 * Thrown when an operation can't proceed due to conflicting data or business rules.
 * This exception includes details about the specific conflicts.
 */
public class ConflictException extends RuntimeException {
    private final Map<String, String> conflicts;

    /**
     * Creates a new ConflictException.
     *
     * @param message   A brief message explaining the conflict.
     * @param conflicts A map of conflict details, usually field names to conflict descriptions.
     *                  This map will be made unmodifiable.
     */
    public ConflictException(String message, Map<String, String> conflicts) {
        super(message);
        this.conflicts = conflicts;
    }

    /**
     * Gets the unmodifiable map of conflicts.
     *
     * @return The map containing conflict identifiers and their messages.
     */
    public Map<String, String> getConflicts() {
        return Collections.unmodifiableMap(conflicts);
    }
}