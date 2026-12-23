package ua.edu.sumdu.personnel.exception;

/**
 * Failure of an external storage: the database or a file. The caller cannot prevent it, so it is checked.
 * The message is written for the user; technical details are kept in the cause.
 */
public class StorageException extends Exception {
    private static final long serialVersionUID = 1L;

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
