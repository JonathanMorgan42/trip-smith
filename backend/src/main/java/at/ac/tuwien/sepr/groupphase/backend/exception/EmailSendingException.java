package at.ac.tuwien.sepr.groupphase.backend.exception;

/**
 * Thrown when there's a problem sending an email.
 */
public class EmailSendingException extends RuntimeException {

    /**
     * Creates a new EmailSendingException.
     *
     * @param message A short explanation of what went wrong.
     * @param cause The original error that caused the email sending to fail
     */
    public EmailSendingException(String message, Throwable cause) {
        super(message, cause);
    }
}
