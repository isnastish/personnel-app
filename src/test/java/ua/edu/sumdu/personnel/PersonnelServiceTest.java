package ua.edu.sumdu.personnel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.edu.sumdu.personnel.dao.ConnectionSettings;
import ua.edu.sumdu.personnel.dao.Database;
import ua.edu.sumdu.personnel.exception.StorageException;
import ua.edu.sumdu.personnel.exception.ValidationException;
import ua.edu.sumdu.personnel.exchange.JsonPersonnelFile;
import ua.edu.sumdu.personnel.model.Department;
import ua.edu.sumdu.personnel.model.DepartmentStatistics;
import ua.edu.sumdu.personnel.model.Employee;
import ua.edu.sumdu.personnel.model.EmployeeFilter;
import ua.edu.sumdu.personnel.model.FullName;
import ua.edu.sumdu.personnel.model.SortOrder;
import ua.edu.sumdu.personnel.service.PersonnelService;

/**
 * Tests with a real PostgreSQL server (docker compose up -d). They use the separate database personnel_test.
 */
class PersonnelServiceTest {
    private static final ConnectionSettings SETTINGS = new ConnectionSettings("localhost", 5432, "personnel_test");
    private static final String LOGIN = "personnel_user";
    private static final String PASSWORD = "personnel_demo";

    @TempDir
    private Path folder;
    private Database database;
    private PersonnelService service;
    private Department it;
    private Department accounting;

    @BeforeEach
    void setUp() throws StorageException {
        database = Database.connect(SETTINGS, LOGIN, PASSWORD);
        service = new PersonnelService(database, new JsonPersonnelFile());
        deleteEverything();
        service.saveDepartment(new Department(null, "IT", "A-301", null));
        service.saveDepartment(new Department(null, "Accounting", "A-105", "+380542000102"));
        accounting = service.findDepartments().get(0);
        it = service.findDepartments().get(1);
        add("1", "Kovalenko", "50000.00", it);
        add("2", "Galagan", "40000.01", it);
        add("3", "Honchar", "30000.00", accounting);
        add("4", "Yizhakevych", "20000.00", it);
    }

    @AfterEach
    void tearDown() throws StorageException {
        deleteEverything();
        database.close();
    }

    private void deleteEverything() throws StorageException {
        for (Employee employee : service.findEmployees(EmployeeFilter.ALL)) {
            service.deleteEmployee(employee);
        }
        for (Department department : service.findDepartments()) {
            service.deleteDepartment(department);
        }
    }

    private void add(String number, String lastName, String salary, Department department) throws StorageException {
        service.saveEmployee(new Employee(null, number, new FullName(lastName, "Oleh", null), "Developer",
                LocalDate.of(2020, 1, 15), new BigDecimal(salary), BigDecimal.ZERO, department));
    }

    private List<String> lastNames(String part, Department department, SortOrder order) throws StorageException {
        return service.findEmployees(new EmployeeFilter(part, department, order)).stream()
                .map(employee -> employee.getFullName().lastName()).toList();
    }

    @Test
    void sortsAlphabeticallyIgnoringCase() throws StorageException {
        add("5", "de Boer", "10000.00", it);
        assertEquals(List.of("de Boer", "Galagan", "Honchar", "Kovalenko", "Yizhakevych"),
                lastNames("", null, SortOrder.ASCENDING));
        assertEquals(List.of("Yizhakevych", "Kovalenko", "Honchar", "Galagan", "de Boer"),
                lastNames("", null, SortOrder.DESCENDING));
    }

    @Test
    void searchesByPartOfLastNameIgnoringCase() throws StorageException {
        assertEquals(List.of("Kovalenko"), lastNames("VAL", null, SortOrder.ASCENDING));
        assertEquals(List.of("Honchar"), lastNames("h", accounting, SortOrder.ASCENDING));
        assertEquals(List.of(), lastNames("%", null, SortOrder.ASCENDING));
        assertEquals(List.of(), lastNames("' OR '1'='1", null, SortOrder.ASCENDING));
    }

    @Test
    void updatesAndDeletesEmployee() throws StorageException {
        Employee old = service.findEmployees(new EmployeeFilter("Honchar", null, SortOrder.ASCENDING)).get(0);
        Employee changed = new Employee(old.getId(), "33", new FullName("Honcharenko", "Viktor", "Andriiovych"),
                "Economist", LocalDate.of(2021, 2, 3), new BigDecimal("31000.50"), new BigDecimal("100.00"), it);
        service.saveEmployee(changed);
        Employee stored = service.findEmployees(new EmployeeFilter("Honcharenko", it, SortOrder.ASCENDING)).get(0);
        assertEquals(old, stored);
        assertEquals("Honcharenko Viktor Andriiovych", stored.getFullName().toString());
        assertEquals(LocalDate.of(2021, 2, 3), stored.getHireDate());
        assertEquals(new BigDecimal("31000.50"), stored.getSalary());
        service.deleteEmployee(stored);
        assertThrows(StorageException.class, () -> service.saveEmployee(stored));
    }

    @Test
    void awardsBonusOnlyToChosenDepartment() throws StorageException {
        assertEquals(3, service.awardBonus(it, new BigDecimal("12.5")));
        List<String> bonuses = service.findEmployees(EmployeeFilter.ALL).stream()
                .map(employee -> employee.getBonus().toString()).toList();
        // Galagan, Honchar (another department), Kovalenko, Yizhakevych
        assertEquals(List.of("5000.00", "0.00", "6250.00", "2500.00"), bonuses);
        assertThrows(ValidationException.class, () -> service.awardBonus(it, new BigDecimal("-1")));
        assertThrows(ValidationException.class, () -> service.awardBonus(it, new BigDecimal("100.01")));
    }

    @Test
    void calculatesAverageSalary() throws StorageException {
        assertEquals(new DepartmentStatistics(3, new BigDecimal("36666.67")), service.calculateStatistics(it));
        service.saveDepartment(new Department(null, "Archive", "B-1", null));
        // Accounting, Archive, IT
        DepartmentStatistics empty = service.calculateStatistics(service.findDepartments().get(1));
        assertEquals(0, empty.employeeCount());
        assertNull(empty.averageSalary());
    }

    @Test
    void explainsDatabaseErrors() {
        assertMessage("personnel number", () -> add("1", "Koval", "100", it));
        assertMessage("department with this name",
                () -> service.saveDepartment(new Department(null, "IT", "A-1", null)));
        assertMessage("has employees", () -> service.deleteDepartment(it));
        assertMessage("login or password", () -> Database.connect(SETTINGS, LOGIN, "wrong"));
        assertMessage("no database with this name",
                () -> Database.connect(new ConnectionSettings("localhost", 5432, "nothing"), LOGIN, PASSWORD));
        assertMessage("Cannot connect",
                () -> Database.connect(new ConnectionSettings("localhost", 1, "personnel_test"), LOGIN, PASSWORD));
    }

    private static void assertMessage(String part, org.junit.jupiter.api.function.Executable action) {
        String message = assertThrows(StorageException.class, action).getMessage();
        assertTrue(message.contains(part), message);
    }

    @Test
    void exportedFileRestoresData() throws StorageException {
        service.awardBonus(it, BigDecimal.TEN);
        List<String> before = describeAll();
        Path file = folder.resolve("personnel.json");
        service.exportTo(file);
        deleteEverything();
        service.importFrom(file);
        assertEquals(before, describeAll());
        service.importFrom(file);
        assertEquals(before, describeAll(), "a repeated import must not create duplicates");
    }

    private List<String> describeAll() throws StorageException {
        return service.findEmployees(EmployeeFilter.ALL).stream()
                .map(e -> String.join("|", e.getPersonnelNumber(), e.getFullName().toString(), e.getPosition(),
                        e.getHireDate().toString(), e.getSalary().toString(), e.getBonus().toString(),
                        e.getDepartment().getName(), e.getDepartment().getLocation(),
                        String.valueOf(e.getDepartment().getPhone())))
                .toList();
    }

    @Test
    void failedImportChangesNothing() throws IOException, StorageException {
        List<String> before = describeAll();
        String department = "{\"departments\":[{\"name\":\"IT\",\"location\":\"NEW\",\"phone\":null}],\"employees\":[";
        String employee = "{\"personnelNumber\":\"1\",\"lastName\":\"New\",\"firstName\":\"Oleh\",\"position\":\"P\","
                + "\"hireDate\":\"2020-01-01\",\"salary\":5,\"bonus\":0,\"department\":\"%s\"}";
        Path file = folder.resolve("bad.json");
        for (String content : List.of("", "null", "[]", "{", "{}", "{\"departments\":[null],\"employees\":[]}",
                department + employee.formatted("Unknown") + "]}",
                department + employee.formatted("IT") + "," + employee.formatted("IT") + "]}",
                department + employee.formatted("IT").replace("\"salary\":5", "\"salary\":-5") + "]}")) {
            Files.writeString(file, content);
            Exception e = assertThrows(Exception.class, () -> service.importFrom(file), content);
            assertTrue(e instanceof StorageException || e instanceof ValidationException, content + " -> " + e);
            assertEquals(before, describeAll());
        }
        assertThrows(StorageException.class, () -> service.importFrom(folder.resolve("missing.json")));
    }

    @Test
    void transactionIsCancelledOnError() throws StorageException {
        assertThrows(StorageException.class, () -> database.inTransaction(() -> {
            add("77", "Temporary", "100", it);
            add("1", "Duplicate", "100", it);
            return null;
        }));
        assertEquals(List.of(), lastNames("Temporary", null, SortOrder.ASCENDING));
        add("78", "Next", "100", it);
        assertEquals(List.of("Next"), lastNames("Next", null, SortOrder.ASCENDING));
    }
}
