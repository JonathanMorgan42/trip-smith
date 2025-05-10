package at.ac.tuwien.sepr.groupphase.backend.exception;

/**
 * A runtime exception that represents that an element could not be found.
 */
public class NotFoundException extends RuntimeException {

    /**
     * Constructor for the exception.
     *
     * @param message Message, detailing what was not found.
     */
    public NotFoundException(String message) {
        super(message);
    }
}
