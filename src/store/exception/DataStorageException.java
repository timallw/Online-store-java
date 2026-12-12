package store.exception;

/** Thrown when a data file cannot be read or written. */
public class DataStorageException extends Exception {

    private static final long serialVersionUID = 1L;

    public DataStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
