package ua.edu.sumdu.personnel.exchange;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import ua.edu.sumdu.personnel.exception.StorageException;
import ua.edu.sumdu.personnel.exception.ValidationException;
import ua.edu.sumdu.personnel.model.Department;
import ua.edu.sumdu.personnel.model.Employee;
import ua.edu.sumdu.personnel.model.FullName;

/**
 * Data about personnel in JSON format. An employee refers to a department by its name.
 */
public class JsonPersonnelFile implements PersonnelFile {
    private final ObjectMapper mapper = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .enable(SerializationFeature.INDENT_OUTPUT)
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();

    @Override
    public void write(Path path, PersonnelData data) throws StorageException {
        Document document = new Document(
                data.departments().stream().map(DepartmentEntry::from).toList(),
                data.employees().stream().map(EmployeeEntry::from).toList());
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            mapper.writeValue(writer, document);
        } catch (IOException e) {
            throw new StorageException("Не вдалося записати файл " + path.getFileName() + ".", e);
        }
    }

    @Override
    public PersonnelData read(Path path) throws StorageException {
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return toData(mapper.readValue(reader, Document.class));
        } catch (JsonProcessingException e) {
            String line = e.getLocation() == null ? "" : " Рядок " + e.getLocation().getLineNr() + ".";
            throw new StorageException("Файл не є правильним файлом JSON з даними про персонал." + line, e);
        } catch (IOException e) {
            throw new StorageException("Не вдалося прочитати файл " + path.getFileName() + ".", e);
        }
    }

    private static PersonnelData toData(Document document) {
        if (document == null || document.departments() == null || document.employees() == null
                || document.departments().contains(null) || document.employees().contains(null)) {
            throw new ValidationException("У файлі мають бути списки departments і employees без порожніх елементів.");
        }
        Map<String, Department> departments = new HashMap<>();
        List<Department> departmentList = new ArrayList<>();
        for (DepartmentEntry entry : document.departments()) {
            Department department = entry.toDepartment();
            departments.put(department.getName(), department);
            departmentList.add(department);
        }
        List<Employee> employees = document.employees().stream()
                .map(entry -> entry.toEmployee(departments.get(entry.department())))
                .toList();
        return new PersonnelData(departmentList, employees);
    }

    /** Root object of the file. */
    private record Document(List<DepartmentEntry> departments, List<EmployeeEntry> employees) {
    }

    private record DepartmentEntry(String name, String location, String phone) {
        static DepartmentEntry from(Department department) {
            return new DepartmentEntry(department.getName(), department.getLocation(), department.getPhone());
        }

        Department toDepartment() {
            return new Department(null, name, location, phone);
        }
    }

    private record EmployeeEntry(String personnelNumber, String lastName, String firstName, String middleName,
                                 String position, LocalDate hireDate, BigDecimal salary, BigDecimal bonus,
                                 String department) {
        static EmployeeEntry from(Employee employee) {
            FullName name = employee.getFullName();
            return new EmployeeEntry(employee.getPersonnelNumber(), name.lastName(), name.firstName(),
                    name.middleName(), employee.getPosition(), employee.getHireDate(), employee.getSalary(),
                    employee.getBonus(), employee.getDepartment().getName());
        }

        /** @param target department with the name from the file, or {@code null} if the file has no such department */
        Employee toEmployee(Department target) {
            return new Employee(null, personnelNumber, new FullName(lastName, firstName, middleName), position,
                    hireDate, salary, bonus, target);
        }
    }
}
