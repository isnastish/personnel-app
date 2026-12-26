package ua.edu.sumdu.personnel.dao;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ua.edu.sumdu.personnel.exception.StorageException;
import ua.edu.sumdu.personnel.model.Department;
import ua.edu.sumdu.personnel.model.Employee;
import ua.edu.sumdu.personnel.model.EmployeeFilter;
import ua.edu.sumdu.personnel.model.FullName;
import ua.edu.sumdu.personnel.model.SortOrder;

/**
 * Employees stored in PostgreSQL.
 */
public class JdbcEmployeeDao extends AbstractJdbcDao implements EmployeeDao {
    private static final String SELECT = """
            SELECT e.id, e.personnel_number, e.last_name, e.first_name, e.middle_name, e.position,
                   e.hire_date, e.salary, e.bonus,
                   d.id AS department_id, d.name AS department_name, d.location, d.phone
            FROM employees e
            JOIN departments d ON d.id = e.department_id
            WHERE e.last_name ILIKE ?
            """;
    private static final String INSERT = """
            INSERT INTO employees (personnel_number, last_name, first_name, middle_name, position,
                                   hire_date, salary, bonus, department_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String UPDATE = """
            UPDATE employees
            SET personnel_number = ?, last_name = ?, first_name = ?, middle_name = ?, position = ?,
                hire_date = ?, salary = ?, bonus = ?, department_id = ?
            WHERE id = ?
            """;
    private static final String DELETE = "DELETE FROM employees WHERE id = ?";
    private static final String SET_BONUS = """
            UPDATE employees
            SET bonus = round(salary * ? / 100, 2)
            WHERE department_id = ?
            """;
    private static final String SAVE = INSERT + """
            ON CONFLICT (personnel_number) DO UPDATE
            SET last_name = EXCLUDED.last_name, first_name = EXCLUDED.first_name,
                middle_name = EXCLUDED.middle_name, position = EXCLUDED.position,
                hire_date = EXCLUDED.hire_date, salary = EXCLUDED.salary, bonus = EXCLUDED.bonus,
                department_id = EXCLUDED.department_id
            """;

    public JdbcEmployeeDao(Database database) {
        super(database);
    }

    @Override
    public List<Employee> findAll() throws StorageException {
        return find(EmployeeFilter.ALL);
    }

    @Override
    public List<Employee> find(EmployeeFilter filter) throws StorageException {
        StringBuilder sql = new StringBuilder(SELECT);
        List<Object> parameters = new ArrayList<>();
        parameters.add("%" + escapeLikePattern(filter.lastNamePart()) + "%");
        if (filter.department() != null) {
            sql.append("AND e.department_id = ?\n");
            parameters.add(filter.department().getId());
        }
        sql.append(orderBy(filter.sortOrder()));
        return query(sql.toString(), JdbcEmployeeDao::mapEmployee, parameters.toArray());
    }

    @Override
    public void insert(Employee employee) throws StorageException {
        execute(INSERT, toParameters(employee).toArray());
    }

    @Override
    public void update(Employee employee) throws StorageException {
        List<Object> parameters = toParameters(employee);
        parameters.add(employee.getId());
        executeForExisting(UPDATE, parameters.toArray());
    }

    @Override
    public void delete(Employee employee) throws StorageException {
        executeForExisting(DELETE, employee.getId());
    }

    @Override
    public int setBonus(Department department, BigDecimal percent) throws StorageException {
        return execute(SET_BONUS, percent, department.getId());
    }

    @Override
    public void save(Employee employee) throws StorageException {
        execute(SAVE, toParameters(employee).toArray());
    }

    /** The direction cannot be a query parameter, so it is chosen from fixed text by the enum. */
    private static String orderBy(SortOrder order) {
        String direction = order == SortOrder.DESCENDING ? "DESC" : "ASC";
        return """
                ORDER BY e.last_name COLLATE "en-x-icu" %1$s, e.first_name COLLATE "en-x-icu" %1$s,
                         e.middle_name COLLATE "en-x-icu" %1$s, e.id
                """.formatted(direction);
    }

    /** Makes the special characters of LIKE match themselves. */
    private static String escapeLikePattern(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static List<Object> toParameters(Employee employee) {
        List<Object> parameters = new ArrayList<>();
        parameters.add(employee.getPersonnelNumber());
        parameters.add(employee.getFullName().lastName());
        parameters.add(employee.getFullName().firstName());
        parameters.add(employee.getFullName().middleName());
        parameters.add(employee.getPosition());
        parameters.add(employee.getHireDate());
        parameters.add(employee.getSalary());
        parameters.add(employee.getBonus());
        parameters.add(employee.getDepartment().getId());
        return parameters;
    }

    private static Employee mapEmployee(ResultSet row) throws SQLException {
        Department department = new Department(row.getInt("department_id"), row.getString("department_name"),
                row.getString("location"), row.getString("phone"));
        FullName fullName = new FullName(row.getString("last_name"), row.getString("first_name"),
                row.getString("middle_name"));
        return new Employee(row.getInt("id"), row.getString("personnel_number"), fullName,
                row.getString("position"), row.getObject("hire_date", LocalDate.class),
                row.getBigDecimal("salary"), row.getBigDecimal("bonus"), department);
    }
}
