package ua.edu.sumdu.personnel.dao;

import java.math.BigDecimal;
import java.util.List;
import ua.edu.sumdu.personnel.exception.StorageException;
import ua.edu.sumdu.personnel.model.Department;
import ua.edu.sumdu.personnel.model.Employee;
import ua.edu.sumdu.personnel.model.EmployeeFilter;

/**
 * Access to employees.
 */
public interface EmployeeDao extends Dao<Employee> {

    /** Returns the employees that match the filter, sorted by full name. */
    List<Employee> find(EmployeeFilter filter) throws StorageException;

    /**
     * Sets the bonus of every employee of a department to a percentage of the current salary.
     *
     * @return number of employees who received the bonus
     */
    int setBonus(Department department, BigDecimal percent) throws StorageException;

    /** Adds an employee, or updates the existing one with the same personnel number. */
    void save(Employee employee) throws StorageException;
}
