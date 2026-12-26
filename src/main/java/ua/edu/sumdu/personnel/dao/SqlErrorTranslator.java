package ua.edu.sumdu.personnel.dao;

import java.sql.SQLException;
import ua.edu.sumdu.personnel.exception.StorageException;

/**
 * Turns technical SQL errors into messages the user can understand.
 */
final class SqlErrorTranslator {

    private SqlErrorTranslator() {
    }

    /**
     * @param e error reported by the JDBC driver
     * @return exception with a message for the user and the original error as its cause
     */
    static StorageException translate(SQLException e) {
        return new StorageException(describe(e), e);
    }

    private static String describe(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        // Error codes: https://www.postgresql.org/docs/current/errcodes-appendix.html
        return switch (state) {
            case "28P01", "28000" -> "Wrong login or password.";
            case "3D000" -> "There is no database with this name.";
            case "42501" -> "You do not have permission for this operation.";
            case "42P01" -> "The database does not have the required tables.";
            case "23505" -> describeDuplicate(e);
            case "23503", "23001" -> "The operation failed: the department has employees or has already been deleted.";
            case "23514", "22003" -> "The value is out of the allowed range.";
            default -> state.startsWith("08")
                    ? "Cannot connect to the database server. Check the address and that the server is running."
                    : "Database error. Details are in the log.";
        };
    }

    private static String describeDuplicate(SQLException e) {
        String message = String.valueOf(e.getMessage());
        if (message.contains("employees_personnel_number_key")) {
            return "An employee with this personnel number already exists.";
        }
        if (message.contains("departments_name_key")) {
            return "A department with this name already exists.";
        }
        return "This record already exists.";
    }
}
