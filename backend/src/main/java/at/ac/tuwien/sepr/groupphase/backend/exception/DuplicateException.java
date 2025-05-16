package at.ac.tuwien.sepr.groupphase.backend.exception;


/**
 * A runtime exception that represents a duplicate on application execution.
 */
public class DuplicateException extends RuntimeException {

    /**
     * Constructs a new {@link DuplicateException}.
     *
     * @param message A detailed message on which object was duplicate.
     */
    public DuplicateException(String message) {
        super(message);
    }
}
