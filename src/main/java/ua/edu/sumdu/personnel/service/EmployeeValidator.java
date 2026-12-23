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
            errors.add("Поле «Табельний номер»: від 1 до 10 цифр.");
        }
        FullName name = employee.getFullName();
        checkName(errors, "Прізвище", name.lastName(), true);
        checkName(errors, "Ім'я", name.firstName(), true);
        checkName(errors, "По батькові", name.middleName(), false);
        FieldChecks.checkRequired(errors, "Посада", employee.getPosition(), 100);
        if (employee.getHireDate() == null) {
            errors.add("Поле «Дата прийняття» обов'язкове.");
        } else if (employee.getHireDate().isAfter(LocalDate.now())) {
            errors.add("Дата прийняття не може бути в майбутньому.");
        }
        FieldChecks.checkMoney(errors, "Зарплата", employee.getSalary());
        if (employee.getSalary() != null && employee.getSalary().signum() == 0) {
            errors.add("Зарплата має бути більшою за нуль.");
        }
        FieldChecks.checkMoney(errors, "Премія", employee.getBonus());
        if (employee.getDepartment() == null) {
            errors.add("Підрозділ не вказано або його не знайдено.");
        }
        return errors;
    }

    private static void checkName(List<String> errors, String field, String value, boolean required) {
        if (value == null || value.isBlank()) {
            if (required) {
                errors.add("Поле «" + field + "» обов'язкове.");
            }
            return;
        }
        FieldChecks.checkLength(errors, field, value, 50);
        if (!NAME.matcher(value).matches()) {
            errors.add("Поле «" + field + "»: лише літери, дефіс, апостроф і пробіл між словами.");
        }
    }
}
