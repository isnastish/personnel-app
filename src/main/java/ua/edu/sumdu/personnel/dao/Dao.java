package ua.edu.sumdu.personnel.dao;

import java.util.List;
import ua.edu.sumdu.personnel.exception.StorageException;
import ua.edu.sumdu.personnel.model.Entity;

/**
 * Basic operations with stored objects.
 *
 * @param <T> type of the objects
 */
public interface Dao<T extends Entity> {

    /** Returns all objects in alphabetical order. */
    List<T> findAll() throws StorageException;

    /** Saves a new object. */
    void insert(T entity) throws StorageException;

    /** Saves changes of an existing object. */
    void update(T entity) throws StorageException;

    /** Deletes an existing object. */
    void delete(T entity) throws StorageException;

    /** Deletes an existing object by Id. */
    void deleteById(Long id) throws StorageException;
}
