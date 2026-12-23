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
            case "28P01", "28000" -> "Неправильний логін або пароль.";
            case "3D000" -> "Базу даних з такою назвою не знайдено.";
            case "42501" -> "У вас немає прав на цю операцію.";
            case "42P01" -> "У базі даних немає потрібних таблиць.";
            case "23505" -> describeDuplicate(e);
            case "23503", "23001" -> "Операцію не виконано: у підрозділі є працівники або підрозділ уже видалено.";
            case "23514", "22003" -> "Значення виходить за допустимі межі.";
            default -> state.startsWith("08")
                    ? "Немає з'єднання із сервером бази даних. Перевірте адресу і чи запущено сервер."
                    : "Помилка бази даних. Подробиці записано в журнал.";
        };
    }

    private static String describeDuplicate(SQLException e) {
        String message = String.valueOf(e.getMessage());
        if (message.contains("employees_personnel_number_key")) {
            return "Працівник з таким табельним номером уже існує.";
        }
        if (message.contains("departments_name_key")) {
            return "Підрозділ з такою назвою вже існує.";
        }
        return "Такий запис уже існує.";
    }
}
