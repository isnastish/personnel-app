package ua.edu.sumdu.personnel.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * An employee who works in one department. Objects of this class are immutable.
 */
public class Employee extends Entity {
    private final String personnelNumber;
    private final FullName fullName;
    private final String position;
    private final LocalDate hireDate;
    private final BigDecimal salary;
    private final BigDecimal bonus;
    private final Department department;

    /**
     * @param id              primary key, or {@code null} for a new employee
     * @param personnelNumber unique personnel number
     * @param fullName        name of the employee
     * @param position        job position
     * @param hireDate        date of employment
     * @param salary          monthly salary, UAH
     * @param bonus           current bonus, UAH
     * @param department      department the employee works in
     */
    public Employee(Integer id, String personnelNumber, FullName fullName, String position,
                    LocalDate hireDate, BigDecimal salary, BigDecimal bonus, Department department) {
        super(id);
        this.personnelNumber = personnelNumber;
        this.fullName = fullName;
        this.position = position;
        this.hireDate = hireDate;
        this.salary = salary;
        this.bonus = bonus;
        this.department = department;
    }

    public String getPersonnelNumber() {
        return personnelNumber;
    }

    public FullName getFullName() {
        return fullName;
    }

    public String getPosition() {
        return position;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public BigDecimal getBonus() {
        return bonus;
    }

    public Department getDepartment() {
        return department;
    }

    @Override
    public String toString() {
        return fullName + " (" + personnelNumber + ")";
    }
}
