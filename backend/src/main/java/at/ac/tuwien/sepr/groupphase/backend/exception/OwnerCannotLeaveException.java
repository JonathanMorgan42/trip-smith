package at.ac.tuwien.sepr.groupphase.backend.exception;

/**
 * A runtime exception that represents that an owner tried to leave his/her trip.
 * This is not allowed since a trip always must have an owner
 */
public class OwnerCannotLeaveException extends RuntimeException {
    /**
     * Constructor for the exception.
     */
    public OwnerCannotLeaveException() {
        super("The owner of a trip cannot leave it since a trip always needs an owner and ownership cannot be passed to another user.");
    }
}
