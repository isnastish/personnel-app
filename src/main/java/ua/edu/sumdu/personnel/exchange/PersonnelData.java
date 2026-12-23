package ua.edu.sumdu.personnel.exchange;

import java.util.List;
import ua.edu.sumdu.personnel.model.Department;
import ua.edu.sumdu.personnel.model.Employee;

/**
 * Everything that is exported to a file or imported from it.
 *
 * @param departments departments
 * @param employees   employees; each refers to one of the departments
 */
public record PersonnelData(List<Department> departments, List<Employee> employees) {
}
