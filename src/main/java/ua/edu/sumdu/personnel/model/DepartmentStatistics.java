package ua.edu.sumdu.personnel.model;

import java.math.BigDecimal;

/**
 * Calculated figures of one department.
 *
 * @param employeeCount number of employees
 * @param averageSalary average salary in UAH, or {@code null} if the department has no employees
 */
public record DepartmentStatistics(int employeeCount, BigDecimal averageSalary) {
}
