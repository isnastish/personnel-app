package ua.edu.sumdu.personnel.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import ua.edu.sumdu.personnel.model.Employee;
import ua.edu.sumdu.personnel.model.FullName;

/**
 * Rules for employees.
 */
public class EmployeeValidator implements Validator<Employee> {
    private static final Pattern PERSONNEL_NUMBER = Pattern.compile("[0-9]{1,10}");
    /** Letters of any alphabet; words may be joined by a hyphen, an apostrophe or a space. */
    private static final Pattern NAME = Pattern.compile("\\p{L}+(?:[-'’ʼ ]\\p{L}+)*");

    @Override
    public List<String> findErrors(Employee employee) {
        List<String> errors = new ArrayList<>();
        String number = employee.getPersonnelNumber();
        if (number == null || !PERSONNEL_NUMBER.matcher(number).matches()) {
            errors.add("Personnel number: 1 to 10 digits.");
        }
        FullName name = employee.getFullName();
        checkName(errors, "Last name", name.lastName(), true);
        checkName(errors, "First name", name.firstName(), true);
        checkName(errors, "Middle name", name.middleName(), false);
        FieldChecks.checkRequired(errors, "Position", employee.getPosition(), 100);
        if (employee.getHireDate() == null) {
            errors.add("Hire date is required.");
        } else if (employee.getHireDate().isAfter(LocalDate.now())) {
            errors.add("Hire date cannot be in the future.");
        }
        FieldChecks.checkMoney(errors, "Salary", employee.getSalary());
        if (employee.getSalary() != null && employee.getSalary().signum() == 0) {
            errors.add("Salary must be greater than zero.");
        }
        FieldChecks.checkMoney(errors, "Bonus", employee.getBonus());
        if (employee.getDepartment() == null) {
            errors.add("The department is missing or was not found.");
        }
        return errors;
    }

    private static void checkName(List<String> errors, String field, String value, boolean required) {
        if (value == null || value.isBlank()) {
            if (required) {
                errors.add(field + " is required.");
            }
            return;
        }
        FieldChecks.checkLength(errors, field, value, 50);
        if (!NAME.matcher(value).matches()) {
            errors.add(field + ": only letters, with a hyphen, an apostrophe or a space between them.");
        }
    }
}
