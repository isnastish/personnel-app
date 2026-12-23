package ua.edu.sumdu.personnel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ua.edu.sumdu.personnel.model.Department;
import ua.edu.sumdu.personnel.model.Employee;
import ua.edu.sumdu.personnel.model.FullName;
import ua.edu.sumdu.personnel.service.DepartmentValidator;
import ua.edu.sumdu.personnel.service.EmployeeValidator;

class ValidatorTest {
    private final EmployeeValidator employees = new EmployeeValidator();
    private final DepartmentValidator departments = new DepartmentValidator();

    private static Employee employee(String number, String lastName, LocalDate hired, String salary) {
        return new Employee(null, number, new FullName(lastName, "Олег", null), "Розробник", hired,
                new BigDecimal(salary), BigDecimal.ZERO, new Department(1, "ІТ", "А-1", null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Їжакевич", "Нечуй-Левицький", "Лук'яненко", "Лук’яненко", "Smith"})
    void acceptsRealLastNames(String lastName) {
        assertTrue(employees.findErrors(employee("1", lastName, LocalDate.now(), "1.50")).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "Іван0в", "-Іванов", "<b>"})
    void rejectsWrongLastNames(String lastName) {
        assertEquals(1, employees.findErrors(employee("1", lastName, LocalDate.now(), "100")).size());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "100000000", "10.555"})
    void rejectsWrongSalary(String salary) {
        assertEquals(1, employees.findErrors(employee("1", "Коваль", LocalDate.now(), salary)).size());
    }

    @Test
    void reportsAllProblemsAtOnce() {
        assertEquals(3, employees.findErrors(
                employee("12a", "", LocalDate.now().plusDays(1), "100")).size());
    }

    @Test
    void checksDepartmentPhone() {
        assertTrue(departments.findErrors(new Department(null, "ІТ", "А-1", "+380 (54) 200-01-01")).isEmpty());
        assertTrue(departments.findErrors(new Department(null, "ІТ", "А-1", null)).isEmpty());
        assertFalse(departments.findErrors(new Department(null, "ІТ", "А-1", "телефон")).isEmpty());
    }
}
