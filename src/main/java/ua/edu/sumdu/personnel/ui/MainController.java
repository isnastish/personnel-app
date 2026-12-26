package ua.edu.sumdu.personnel.ui;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import ua.edu.sumdu.personnel.exception.ValidationException;
import ua.edu.sumdu.personnel.exchange.PersonnelData;
import ua.edu.sumdu.personnel.model.Department;
import ua.edu.sumdu.personnel.model.DepartmentStatistics;
import ua.edu.sumdu.personnel.model.Employee;
import ua.edu.sumdu.personnel.model.EmployeeFilter;
import ua.edu.sumdu.personnel.model.SortOrder;
import ua.edu.sumdu.personnel.service.PersonnelService;

/**
 * Main window: lists of employees and departments and operations with them.
 */
public class MainController {
    /** Item of the department list that means "no filter". It is never saved. */
    private static final Department ALL_DEPARTMENTS = new Department(null, "All departments", "", null);
    private static final String JSON_FILE = "personnel.json";

    private final PersonnelService service;
    private final BackgroundRunner runner;

    @FXML private Node root;
    @FXML private TextField searchField;
    @FXML private ComboBox<Department> departmentFilter;
    @FXML private ComboBox<SortOrder> sortBox;
    @FXML private TableView<Employee> employeeTable;
    @FXML private TableColumn<Employee, String> numberColumn;
    @FXML private TableColumn<Employee, String> nameColumn;
    @FXML private TableColumn<Employee, String> positionColumn;
    @FXML private TableColumn<Employee, String> employeeDepartmentColumn;
    @FXML private TableColumn<Employee, String> hireDateColumn;
    @FXML private TableColumn<Employee, String> salaryColumn;
    @FXML private TableColumn<Employee, String> bonusColumn;
    @FXML private Button editEmployeeButton;
    @FXML private Button deleteEmployeeButton;
    @FXML private TableView<Department> departmentTable;
    @FXML private TableColumn<Department, String> departmentNameColumn;
    @FXML private TableColumn<Department, String> locationColumn;
    @FXML private TableColumn<Department, String> phoneColumn;
    @FXML private Button editDepartmentButton;
    @FXML private Button deleteDepartmentButton;
    @FXML private Node departmentPanel;
    @FXML private Label departmentLabel;
    @FXML private Label employeeCountLabel;
    @FXML private Label averageSalaryLabel;
    @FXML private TextField percentField;
    @FXML private Label statusLabel;

    MainController(PersonnelService service, BackgroundRunner runner) {
        this.service = service;
        this.runner = runner;
    }

    @FXML
    private void initialize() {
        setUpEmployeeTable();
        setUpDepartmentTable();
        sortBox.getItems().setAll(SortOrder.values());
        sortBox.setValue(SortOrder.ASCENDING);
        departmentFilter.getItems().setAll(ALL_DEPARTMENTS);
        departmentFilter.setValue(ALL_DEPARTMENTS);

        searchField.textProperty().addListener((property, oldValue, newValue) -> loadEmployees());
        sortBox.valueProperty().addListener((property, oldValue, newValue) -> loadEmployees());
        departmentFilter.setOnAction(event -> loadEmployees());
        refresh();
    }

    private void setUpEmployeeTable() {
        setText(numberColumn, Employee::getPersonnelNumber);
        setText(nameColumn, employee -> employee.getFullName().toString());
        setText(positionColumn, Employee::getPosition);
        setText(employeeDepartmentColumn, employee -> employee.getDepartment().getName());
        setText(hireDateColumn, employee -> Formats.date(employee.getHireDate()));
        setText(salaryColumn, employee -> Formats.money(employee.getSalary()));
        setText(bonusColumn, employee -> Formats.money(employee.getBonus()));
        BooleanBinding nothingSelected = employeeTable.getSelectionModel().selectedItemProperty().isNull();
        editEmployeeButton.disableProperty().bind(nothingSelected);
        deleteEmployeeButton.disableProperty().bind(nothingSelected);
        onDoubleClick(employeeTable, this::editEmployee);
    }

    private void setUpDepartmentTable() {
        setText(departmentNameColumn, Department::getName);
        setText(locationColumn, Department::getLocation);
        setText(phoneColumn, department -> department.getPhone() == null ? "—" : department.getPhone());
        BooleanBinding nothingSelected = departmentTable.getSelectionModel().selectedItemProperty().isNull();
        editDepartmentButton.disableProperty().bind(nothingSelected);
        deleteDepartmentButton.disableProperty().bind(nothingSelected);
        departmentPanel.disableProperty().bind(nothingSelected);
        departmentTable.getSelectionModel().selectedItemProperty()
                .addListener((property, oldValue, newValue) -> loadStatistics());
        onDoubleClick(departmentTable, this::editDepartment);
    }

    private static <T> void setText(TableColumn<T, String> column, Function<T, String> text) {
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(text.apply(cell.getValue())));
    }

    private static <T> void onDoubleClick(TableView<T> table, Runnable action) {
        table.setRowFactory(view -> {
            TableRow<T> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    action.run();
                }
            });
            return row;
        });
    }

    // Loading

    private void refresh() {
        run(service::findDepartments, this::showDepartments);
    }

    private void showDepartments(List<Department> departments) {
        Department selected = departmentTable.getSelectionModel().getSelectedItem();
        showItems(departmentTable, departments);
        departmentTable.getSelectionModel().select(departments.indexOf(selected));

        Department filter = departmentFilter.getValue();
        List<Department> choices = new ArrayList<>();
        choices.add(ALL_DEPARTMENTS);
        choices.addAll(departments);
        // Replacing the items must not start loading: it is done once below.
        var loadOnChange = departmentFilter.getOnAction();
        departmentFilter.setOnAction(null);
        departmentFilter.setValue(null);
        departmentFilter.getItems().setAll(choices);
        departmentFilter.setValue(choices.get(Math.max(choices.indexOf(filter), 0)));
        departmentFilter.setOnAction(loadOnChange);

        loadEmployees();
        loadStatistics();
    }

    /**
     * Replaces the rows of a table. Entities with the same key are equal, so without an explicit refresh
     * the table would keep the old text of a changed row.
     */
    private static <T> void showItems(TableView<T> table, List<T> items) {
        table.setItems(FXCollections.observableArrayList(items));
        table.refresh();
    }

    private void loadEmployees() {
        Department department = departmentFilter.getValue();
        EmployeeFilter filter = new EmployeeFilter(searchField.getText().strip(),
                department == ALL_DEPARTMENTS ? null : department, sortBox.getValue());
        run(() -> service.findEmployees(filter), employees -> {
            showItems(employeeTable, employees);
            statusLabel.setText("Employees shown: " + employees.size());
        });
    }

    private void loadStatistics() {
        Department department = departmentTable.getSelectionModel().getSelectedItem();
        if (department == null) {
            departmentLabel.setText("Select a department in the table");
            employeeCountLabel.setText("—");
            averageSalaryLabel.setText("—");
            return;
        }
        departmentLabel.setText(department.getName());
        run(() -> service.calculateStatistics(department), this::showStatistics);
    }

    private void showStatistics(DepartmentStatistics statistics) {
        employeeCountLabel.setText(String.valueOf(statistics.employeeCount()));
        averageSalaryLabel.setText(statistics.averageSalary() == null
                ? "no employees" : Formats.money(statistics.averageSalary()) + " UAH");
    }

    // Employees

    @FXML
    private void clearSearch() {
        searchField.clear();
        departmentFilter.setValue(ALL_DEPARTMENTS);
    }

    @FXML
    private void addEmployee() {
        openEmployeeDialog(null, "New employee");
    }

    @FXML
    private void editEmployee() {
        openEmployeeDialog(employeeTable.getSelectionModel().getSelectedItem(), "Edit employee");
    }

    private void openEmployeeDialog(Employee employee, String title) {
        List<Department> departments = List.copyOf(departmentTable.getItems());
        if (departments.isEmpty()) {
            Messages.showError(window(), new ValidationException("Add at least one department first."));
            return;
        }
        EmployeeDialog dialog = new EmployeeDialog(employee, departments, runner, service::saveEmployee);
        if (dialog.showAndWait(window(), title, "employee-dialog.fxml")) {
            refresh();
        }
    }

    @FXML
    private void deleteEmployee() {
        Employee employee = employeeTable.getSelectionModel().getSelectedItem();
        if (Messages.confirm(window(), "Delete employee " + employee + "? This cannot be undone.",
                "Delete")) {
            change(() -> service.deleteEmployee(employee));
        }
    }

    // Departments

    @FXML
    private void addDepartment() {
        openDepartmentDialog(null, "New department");
    }

    @FXML
    private void editDepartment() {
        openDepartmentDialog(departmentTable.getSelectionModel().getSelectedItem(), "Edit department");
    }

    private void openDepartmentDialog(Department department, String title) {
        DepartmentDialog dialog = new DepartmentDialog(department, runner, service::saveDepartment);
        if (dialog.showAndWait(window(), title, "department-dialog.fxml")) {
            refresh();
        }
    }

    @FXML
    private void deleteDepartment() {
        Department department = departmentTable.getSelectionModel().getSelectedItem();
        if (Messages.confirm(window(), "Delete department \"" + department + "\"? This cannot be undone.",
                "Delete")) {
            change(() -> service.deleteDepartment(department));
        }
    }

    @FXML
    private void awardBonus() {
        Department department = departmentTable.getSelectionModel().getSelectedItem();
        try {
            BigDecimal percent = Formats.parseNumber(percentField.getText(), "Bonus, %");
            String question = "Award the employees of \"" + department + "\" a bonus of "
                    + percentField.getText().strip() + "% of salary? It will replace the previous bonus.";
            if (Messages.confirm(window(), question, "Award")) {
                run(() -> service.awardBonus(department, percent), count -> {
                    percentField.clear();
                    refresh();
                    Messages.showInformation(window(), "Bonus awarded. Number of employees: " + count + ".");
                });
            }
        } catch (ValidationException e) {
            Messages.showError(window(), e);
        }
    }

    // Files

    @FXML
    private void exportData() {
        FileChooser chooser = createFileChooser("Export data");
        chooser.setInitialFileName(JSON_FILE);
        File file = chooser.showSaveDialog(window());
        if (file != null) {
            exportTo(file.toPath());
        }
    }

    @FXML
    private void importData() {
        File file = createFileChooser("Import data").showOpenDialog(window());
        if (file != null && Messages.confirm(window(), "Import data from the file " + file.getName()
                + "? Records with the same department names and personnel numbers will be updated.", "Import")) {
            importFrom(file.toPath());
        }
    }

    void exportTo(Path path) {
        run(() -> service.exportTo(path), data -> Messages.showInformation(window(), "Exported. " + describe(data)));
    }

    void importFrom(Path path) {
        run(() -> service.importFrom(path), data -> {
            refresh();
            Messages.showInformation(window(), "Imported. " + describe(data));
        });
    }

    private static String describe(PersonnelData data) {
        return "Departments: " + data.departments().size() + ", employees: " + data.employees().size() + ".";
    }

    private static FileChooser createFileChooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON files", "*.json"));
        return chooser;
    }

    // Common

    private Window window() {
        return root.getScene().getWindow();
    }

    private <T> void run(Callable<T> operation, Consumer<T> onSuccess) {
        runner.run(operation, onSuccess, error -> Messages.showError(window(), error));
    }

    /** Runs an operation without a result and reloads the tables. */
    private void change(Change change) {
        run(() -> {
            change.run();
            return null;
        }, result -> refresh());
    }

    @FunctionalInterface
    private interface Change {
        void run() throws Exception;
    }
}
