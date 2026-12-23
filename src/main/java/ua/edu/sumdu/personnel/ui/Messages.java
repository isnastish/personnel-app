package ua.edu.sumdu.personnel.ui;

import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.stage.Window;
import ua.edu.sumdu.personnel.exception.StorageException;
import ua.edu.sumdu.personnel.exception.ValidationException;

/**
 * Messages for the user.
 */
final class Messages {
    static final ButtonType CANCEL = new ButtonType("Скасувати", ButtonData.CANCEL_CLOSE);
    private static final Logger LOGGER = Logger.getLogger(Messages.class.getName());
    private static final int LONG_MESSAGE = 300;

    private Messages() {
    }

    static void showInformation(Window owner, String text) {
        show(owner, AlertType.INFORMATION, "Готово", text);
    }

    /** Shows a short explanation; technical details go to the log. */
    static void showError(Window owner, Throwable error) {
        show(owner, AlertType.ERROR, "Помилка", describe(error));
    }

    /** Text of an error for the user. Unexpected errors and causes are written to the log. */
    static String describe(Throwable error) {
        if (error instanceof ValidationException) {
            return error.getMessage();
        }
        LOGGER.log(Level.WARNING, "Operation failed", error);
        return error instanceof StorageException ? error.getMessage()
                : "Неочікувана помилка. Подробиці записано в журнал.";
    }

    static boolean confirm(Window owner, String question, String actionName) {
        ButtonType action = new ButtonType(actionName, ButtonData.OK_DONE);
        Alert alert = new Alert(AlertType.CONFIRMATION, question, action, CANCEL);
        prepare(alert, owner, "Підтвердження");
        return alert.showAndWait().filter(action::equals).isPresent();
    }

    private static void show(Window owner, AlertType type, String title, String text) {
        Alert alert = new Alert(type, text, ButtonType.OK);
        prepare(alert, owner, title);
        if (text.length() > LONG_MESSAGE) {
            TextArea area = new TextArea(text);
            area.setEditable(false);
            area.setWrapText(true);
            alert.getDialogPane().setContent(area);
        }
        alert.showAndWait();
    }

    private static void prepare(Alert alert, Window owner, String title) {
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
    }
}
