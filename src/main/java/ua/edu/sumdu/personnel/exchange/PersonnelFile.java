package ua.edu.sumdu.personnel.exchange;

import java.nio.file.Path;
import ua.edu.sumdu.personnel.exception.StorageException;

/**
 * File format for exchanging data about personnel.
 */
public interface PersonnelFile {

    /** Writes the data to a file, replacing its contents. */
    void write(Path path, PersonnelData data) throws StorageException;

    /**
     * Reads data from a file. The objects have no keys, because keys belong to a particular database.
     */
    PersonnelData read(Path path) throws StorageException;
}
