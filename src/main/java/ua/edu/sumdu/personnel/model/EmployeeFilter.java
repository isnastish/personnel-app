package ua.edu.sumdu.personnel.model;

/**
 * Conditions for selecting employees.
 *
 * @param lastNamePart part of the last name; an empty string matches everyone
 * @param department   department, or {@code null} for all departments
 * @param sortOrder    order by full name
 */
public record EmployeeFilter(String lastNamePart, Department department, SortOrder sortOrder) {

    /** Selects all employees in alphabetical order. */
    public static final EmployeeFilter ALL = new EmployeeFilter("", null, SortOrder.ASCENDING);
}
