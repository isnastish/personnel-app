package ua.edu.sumdu.personnel.dao;

import ua.edu.sumdu.personnel.exception.StorageException;
import ua.edu.sumdu.personnel.model.Department;
import ua.edu.sumdu.personnel.model.DepartmentStatistics;

/**
 * Access to departments.
 */
public interface DepartmentDao extends Dao<Department> {

    /**
     * Calculates the number of employees and the average salary of a department.
     */
    DepartmentStatistics calculateStatistics(Department department) throws StorageException;

    /**
     * Adds a department, or updates the existing one with the same name.
     *
     * @return the saved department with its key
     */
    Department save(Department department) throws StorageException;
}
