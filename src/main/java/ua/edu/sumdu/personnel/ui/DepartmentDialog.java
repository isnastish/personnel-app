package ua.edu.sumdu.personnel.ui;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import ua.edu.sumdu.personnel.model.Department;

/**
 * Window for adding and editing a department.
 */
class DepartmentDialog extends EntityDialog<Department> {
    private final Department original;

    @FXML private TextField nameField;
    @FXML private TextField locationField;
    @FXML private TextField phoneField;

    /**
     * @param original department to edit, or {@code null} to add a new one
     */
    DepartmentDialog(Department original, BackgroundRunner runner, Saver<Department> saver) {
        super(runner, saver);
        this.original = original;
    }

    @FXML
    private void initialize() {
        if (original != null) {
            nameField.setText(original.getName());
            locationField.setText(original.getLocation());
            phoneField.setText(original.getPhone());
        }
    }

    @Override
    protected Department readForm() {
        return new Department(original == null ? null : original.getId(),
                Formats.optionalText(nameField.getText()), Formats.optionalText(locationField.getText()),
                Formats.optionalText(phoneField.getText()));
    }
}
