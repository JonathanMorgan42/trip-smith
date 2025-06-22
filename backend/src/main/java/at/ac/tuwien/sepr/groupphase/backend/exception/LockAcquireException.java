package at.ac.tuwien.sepr.groupphase.backend.exception;

/**
 * A runtime exception that represents that a lock could not be acquired.
 */
public class LockAcquireException extends RuntimeException {
    /**
     * Constructor for the exception.
     *
     * @param message Message, detailing what was not found.
     */
    public LockAcquireException(String message) {
        super(message);
    }
}
