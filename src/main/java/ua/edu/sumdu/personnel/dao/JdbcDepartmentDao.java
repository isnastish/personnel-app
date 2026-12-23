package ua.edu.sumdu.personnel.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import ua.edu.sumdu.personnel.exception.StorageException;
import ua.edu.sumdu.personnel.model.Department;
import ua.edu.sumdu.personnel.model.DepartmentStatistics;

/**
 * Departments stored in PostgreSQL.
 */
public class JdbcDepartmentDao extends AbstractJdbcDao implements DepartmentDao {
    private static final String FIND_ALL = """
            SELECT id, name, location, phone
            FROM departments
            ORDER BY name COLLATE "uk-x-icu"
            """;
    private static final String INSERT = "INSERT INTO departments (name, location, phone) VALUES (?, ?, ?)";
    private static final String UPDATE = "UPDATE departments SET name = ?, location = ?, phone = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM departments WHERE id = ?";
    private static final String STATISTICS = """
            SELECT count(*) AS employee_count, round(avg(salary), 2) AS average_salary
            FROM employees
            WHERE department_id = ?
            """;
    private static final String SAVE = """
            INSERT INTO departments (name, location, phone) VALUES (?, ?, ?)
            ON CONFLICT (name) DO UPDATE SET location = EXCLUDED.location, phone = EXCLUDED.phone
            RETURNING id, name, location, phone
            """;

    public JdbcDepartmentDao(Database database) {
        super(database);
    }

    @Override
    public List<Department> findAll() throws StorageException {
        return query(FIND_ALL, JdbcDepartmentDao::mapDepartment);
    }

    @Override
    public void insert(Department department) throws StorageException {
        execute(INSERT, department.getName(), department.getLocation(), department.getPhone());
    }

    @Override
    public void update(Department department) throws StorageException {
        executeForExisting(UPDATE, department.getName(), department.getLocation(), department.getPhone(),
                department.getId());
    }

    @Override
    public void delete(Department department) throws StorageException {
        executeForExisting(DELETE, department.getId());
    }

    @Override
    public DepartmentStatistics calculateStatistics(Department department) throws StorageException {
        return query(STATISTICS,
                row -> new DepartmentStatistics(row.getInt("employee_count"), row.getBigDecimal("average_salary")),
                department.getId()).get(0);
    }

    @Override
    public Department save(Department department) throws StorageException {
        return query(SAVE, JdbcDepartmentDao::mapDepartment,
                department.getName(), department.getLocation(), department.getPhone()).get(0);
    }

    private static Department mapDepartment(ResultSet row) throws SQLException {
        return new Department(row.getInt("id"), row.getString("name"), row.getString("location"),
                row.getString("phone"));
    }
}
