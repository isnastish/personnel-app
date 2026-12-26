package ua.edu.sumdu.personnel.service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import ua.edu.sumdu.personnel.model.Department;

/**
 * Rules for departments.
 */
public class DepartmentValidator implements Validator<Department> {
    private static final Pattern PHONE = Pattern.compile("\\+?[0-9 ()-]{5,20}");

    @Override
    public List<String> findErrors(Department department) {
        List<String> errors = new ArrayList<>();
        FieldChecks.checkRequired(errors, "Name", department.getName(), 100);
        FieldChecks.checkRequired(errors, "Location", department.getLocation(), 100);
        String phone = department.getPhone();
        if (phone != null && (phone.length() > 20 || !PHONE.matcher(phone).matches())) {
            errors.add("Phone: 5 to 20 digits, spaces, brackets or hyphens; it may start with +.");
        }
        return errors;
    }
}
