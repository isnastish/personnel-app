package ua.edu.sumdu.personnel.exception;

import java.util.List;

/**
 * Data entered by the user or read from a file breaks the rules. The caller can prevent it, so it is unchecked.
 */
public class ValidationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * @param errors messages for the user, one for each problem
     */
    public ValidationException(List<String> errors) {
        super(String.join(System.lineSeparator(), errors));
    }

    public ValidationException(String error) {
        super(error);
    }
}
