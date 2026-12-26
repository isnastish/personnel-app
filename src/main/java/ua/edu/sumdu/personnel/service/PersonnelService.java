package ua.edu.sumdu.personnel.service;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import ua.edu.sumdu.personnel.dao.Database;
import ua.edu.sumdu.personnel.dao.DepartmentDao;
import ua.edu.sumdu.personnel.dao.EmployeeDao;
import ua.edu.sumdu.personnel.dao.JdbcDepartmentDao;
import ua.edu.sumdu.personnel.dao.JdbcEmployeeDao;
import ua.edu.sumdu.personnel.exception.StorageException;
import ua.edu.sumdu.personnel.exception.ValidationException;
import ua.edu.sumdu.personnel.exchange.PersonnelData;
import ua.edu.sumdu.personnel.exchange.PersonnelFile;
import ua.edu.sumdu.personnel.model.Department;
import ua.edu.sumdu.personnel.model.DepartmentStatistics;
import ua.edu.sumdu.personnel.model.Employee;
import ua.edu.sumdu.personnel.model.EmployeeFilter;

/**
 * Operations of the application. The user interface works only with this class and knows nothing about SQL or files.
 */
public class PersonnelService {
    private static final BigDecimal MAX_BONUS_PERCENT = new BigDecimal("100");

    private final Database database;
    private final DepartmentDao departmentDao;
    private final EmployeeDao employeeDao;
    private final PersonnelFile personnelFile;
    private final Validator<Department> departmentValidator = new DepartmentValidator();
    private final Validator<Employee> employeeValidator = new EmployeeValidator();

    /**
     * @param database      open database
     * @param personnelFile format of the files for export and import
     */
    public PersonnelService(Database database, PersonnelFile personnelFile) {
        this.database = database;
        this.departmentDao = new JdbcDepartmentDao(database);
        this.employeeDao = new JdbcEmployeeDao(database);
        this.personnelFile = personnelFile;
    }

    public List<Department> findDepartments() throws StorageException {
        return departmentDao.findAll();
    }

    public List<Employee> findEmployees(EmployeeFilter filter) throws StorageException {
        return employeeDao.find(filter);
    }

    /** Adds a new department or saves changes of an existing one. */
    public void saveDepartment(Department department) throws StorageException {
        departmentValidator.validate(department);
        if (department.isNew()) {
            departmentDao.insert(department);
        } else {
            departmentDao.update(department);
        }
    }

    /** Adds a new employee or saves changes of an existing one. */
    public void saveEmployee(Employee employee) throws StorageException {
        employeeValidator.validate(employee);
        if (employee.isNew()) {
            employeeDao.insert(employee);
        } else {
            employeeDao.update(employee);
        }
    }

    /** Deletes a department. A department with employees cannot be deleted. */
    public void deleteDepartment(Department department) throws StorageException {
        departmentDao.delete(department);
    }

    public void deleteEmployee(Employee employee) throws StorageException {
        employeeDao.delete(employee);
    }

    /**
     * Gives a bonus to every employee of a department. It replaces the previous bonus; 0 % cancels it.
     *
     * @param percent percentage of the current salary, from 0 to 100
     * @return number of employees who received the bonus
     */
    public int awardBonus(Department department, BigDecimal percent) throws StorageException {
        if (percent.signum() < 0 || percent.compareTo(MAX_BONUS_PERCENT) > 0) {
            throw new ValidationException("The bonus percentage must be from 0 to 100.");
        }
        return employeeDao.setBonus(department, percent);
    }

    public DepartmentStatistics calculateStatistics(Department department) throws StorageException {
        return departmentDao.calculateStatistics(department);
    }

    /**
     * Writes all departments and employees to a file.
     *
     * @return the exported data
     */
    public PersonnelData exportTo(Path path) throws StorageException {
        PersonnelData data = new PersonnelData(departmentDao.findAll(), employeeDao.findAll());
        personnelFile.write(path, data);
        return data;
    }

    /**
     * Adds data from a file. Departments with the same name and employees with the same personnel number are updated,
     * other records stay unchanged. If anything is wrong, nothing is saved.
     *
     * @return the imported data
     */
    public PersonnelData importFrom(Path path) throws StorageException {
        PersonnelData data = personnelFile.read(path);
        validateImport(data);
        return database.inTransaction(() -> {
            Map<String, Department> saved = new HashMap<>();
            for (Department department : data.departments()) {
                saved.put(department.getName(), departmentDao.save(department));
            }
            for (Employee employee : data.employees()) {
                employeeDao.save(withDepartment(employee, saved.get(employee.getDepartment().getName())));
            }
            return data;
        });
    }

    private void validateImport(PersonnelData data) {
        List<String> errors = new ArrayList<>();
        Set<String> names = new HashSet<>();
        for (Department department : data.departments()) {
            String label = "Department \"" + department.getName() + "\": ";
            departmentValidator.findErrors(department).forEach(error -> errors.add(label + error));
            if (!names.add(department.getName())) {
                errors.add(label + "appears in the file more than once.");
            }
        }
        Set<String> numbers = new HashSet<>();
        for (Employee employee : data.employees()) {
            String label = "Employee " + employee.getPersonnelNumber() + ": ";
            employeeValidator.findErrors(employee).forEach(error -> errors.add(label + error));
            if (!numbers.add(employee.getPersonnelNumber())) {
                errors.add(label + "the personnel number appears in the file more than once.");
            }
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private static Employee withDepartment(Employee employee, Department department) {
        return new Employee(employee.getId(), employee.getPersonnelNumber(), employee.getFullName(),
                employee.getPosition(), employee.getHireDate(), employee.getSalary(), employee.getBonus(), department);
    }
}
