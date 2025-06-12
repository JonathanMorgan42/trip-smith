package at.ac.tuwien.sepr.groupphase.backend.exception;

/**
 * A runtime exception that represents that a provided invite token was invalid.
 */
public class InvalidInviteTokenException extends RuntimeException {

    /**
     * Constructor for the exception.
     *
     * @param message Message, detailing why the invite token was invalid
     */
    public InvalidInviteTokenException(String message) {
        super(message);
    }
}
