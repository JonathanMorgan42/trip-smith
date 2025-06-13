package at.ac.tuwien.sepr.groupphase.backend.exception;

/**
 * A runtime exception that represents that an owner tried to leave his/her trip.
 * This is not allowed since a trip always must have an owner
 */
public class OwnerCannotLeaveException extends RuntimeException {
    /**
     * Constructor for the exception.
     *
     * @param message Message, detailing why the action is not allowed
     */
    public OwnerCannotLeaveException(String message) {
        super(message);
    }
}
