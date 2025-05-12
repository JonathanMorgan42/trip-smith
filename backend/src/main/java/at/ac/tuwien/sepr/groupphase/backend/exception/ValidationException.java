package at.ac.tuwien.sepr.groupphase.backend.exception;

import java.util.Collections;
import java.util.List;

/**
 * A runtime exception that represents validation failures during application execution.
 */
public class ValidationException extends RuntimeException {

    /**
     * A List representing the validation failures that caused the exception.
     */
    private final List<String> validationErrors;

    /**
     * Constructs a new ValidationException with the specified detail message and list of validation failures.
     *
     * @param message   The detail message, which provides more context about the exception.
     * @param validationErrors A List representing the failed validations that caused the exception.
     */
    public ValidationException(String message, List<String> validationErrors) {
        super(message);
        this.validationErrors = validationErrors;
    }

    /**
     * Retrieves an unmodifiable view of the conflict map associated with this exception.
     * The key represents the identifier or context where the conflict occurred,
     * and the value provides additional details or descriptions of the specific conflict.
     *
     * @return An unmodifiable map of conflicts.
     */
    public List<String> getValidationFailures() {
        return Collections.unmodifiableList(validationErrors);
    }
}
