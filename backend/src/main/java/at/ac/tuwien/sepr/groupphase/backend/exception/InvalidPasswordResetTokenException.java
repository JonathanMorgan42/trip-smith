package at.ac.tuwien.sepr.groupphase.backend.exception;

/**
 * A runtime exception that represents that a provided invite token was invalid.
 */
public class InvalidPasswordResetTokenException extends RuntimeException {

    /**
     * Constructor for the exception.
     *
     * @param message Message, detailing why the password reset token was invalid
     */
    public InvalidPasswordResetTokenException(String message) {
        super(message);
    }
}
