# Personnel records

Desktop application for keeping records of employees and departments. Coursework for the course "Object-Oriented Programming in Java", variant 1.

## Features

- logging in to a PostgreSQL database with a login and password;
- viewing, adding, editing and deleting employees and departments;
- searching employees by last name or a part of it, filtering by department, sorting by full name;
- awarding a bonus to the employees of a department as a percentage of salary;
- average salary of a department;
- exporting and importing data in JSON format.

## Technologies

Java 25, JavaFX 25, JDBC, PostgreSQL 17, Jackson, JUnit 5, Maven, Docker.

## Running

You need JDK 25, Maven and Docker. Maven must use JDK 25 or newer (check with `mvn -version`).

1. Start the database (the tables and fictional demo data are created automatically):

   ```bash
   docker compose up -d --wait
   ```

2. Start the application:

   ```bash
   mvn javafx:run
   ```

   Or in IntelliJ IDEA: open `pom.xml` as a project, choose JDK 25 and run the `Launcher` configuration.

3. Log in. The account is only for the local demo database: login `personnel_user`, password `personnel_demo`.

## Tests

```bash
mvn test
```

The tests work with a real PostgreSQL server but use the separate database `personnel_test`, so they do not change the demo data.

## Structure

| Package | Purpose |
|---|---|
| `model` | domain entities: `Entity`, `Employee`, `Department` |
| `dao` | database connection and SQL queries (`PreparedStatement`) |
| `service` | application operations and data validation |
| `exchange` | reading and writing JSON files |
| `ui` | JavaFX windows and their controllers |
| `exception` | custom exceptions |

The SQL scripts of the database are in the `db` folder. Errors are written to `logs/personnel.log`.
