package ua.edu.sumdu.personnel.service;

import java.util.List;
import ua.edu.sumdu.personnel.exception.ValidationException;

/**
 * Checks that an object follows the rules of the subject area.
 *
 * @param <T> type of the object
 */
@FunctionalInterface
public interface Validator<T> {

    /**
     * @return messages for the user, one for each problem; an empty list if the object is correct
     */
    List<String> findErrors(T object);

    /**
     * @throws ValidationException if the object is not correct
     */
    default void validate(T object) {
        List<String> errors = findErrors(object);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
