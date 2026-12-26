package ua.edu.sumdu.personnel.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import ua.edu.sumdu.personnel.exception.ValidationException;
import ua.edu.sumdu.personnel.model.Department;
import ua.edu.sumdu.personnel.model.Employee;
import ua.edu.sumdu.personnel.model.FullName;

/**
 * Window for adding and editing an employee.
 */
class EmployeeDialog extends EntityDialog<Employee> {
    private final Employee original;
    private final List<Department> departments;

    @FXML private TextField numberField;
    @FXML private TextField lastNameField;
    @FXML private TextField firstNameField;
    @FXML private TextField middleNameField;
    @FXML private TextField positionField;
    @FXML private DatePicker hireDatePicker;
    @FXML private TextField salaryField;
    @FXML private ComboBox<Department> departmentBox;

    /**
     * @param original    employee to edit, or {@code null} to add a new one
     * @param departments departments to choose from
     */
    EmployeeDialog(Employee original, List<Department> departments, BackgroundRunner runner,
                   Saver<Employee> saver) {
        super(runner, saver);
        this.original = original;
        this.departments = departments;
    }

    @FXML
    private void initialize() {
        hireDatePicker.setConverter(Formats.dateConverter());
        departmentBox.getItems().setAll(departments);
        // System.out.println(hireDatePicker.getValue());
        if (original == null) {
            hireDatePicker.setValue(LocalDate.now());
            return;
        }
        numberField.setText(original.getPersonnelNumber());
        lastNameField.setText(original.getFullName().lastName());
        firstNameField.setText(original.getFullName().firstName());
        middleNameField.setText(original.getFullName().middleName());
        positionField.setText(original.getPosition());
        hireDatePicker.setValue(original.getHireDate());
        salaryField.setText(Formats.money(original.getSalary()));
        departmentBox.setValue(original.getDepartment());
    }

    @Override
    protected Employee readForm() {
        FullName fullName = new FullName(Formats.optionalText(lastNameField.getText()),
                Formats.optionalText(firstNameField.getText()), Formats.optionalText(middleNameField.getText()));
        return new Employee(original == null ? null : original.getId(),
                Formats.optionalText(numberField.getText()), fullName,
                Formats.optionalText(positionField.getText()), readHireDate(),
                Formats.parseNumber(salaryField.getText(), "Salary"),
                original == null ? BigDecimal.ZERO : original.getBonus(), departmentBox.getValue());
    }

    /** Reads the typed text too: the picker keeps the old value until it loses focus. */
    private LocalDate readHireDate() {
        String text = hireDatePicker.getEditor().getText();
        LocalDate date = hireDatePicker.getConverter().fromString(text);
        if (date == null && !text.isBlank()) {
            throw new ValidationException("Hire date: enter a date as DD.MM.YYYY.");
        }
        return date;
    }
}
