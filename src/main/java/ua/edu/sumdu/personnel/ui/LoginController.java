package ua.edu.sumdu.personnel.ui;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import ua.edu.sumdu.personnel.dao.ConnectionSettings;
import ua.edu.sumdu.personnel.dao.Database;
import ua.edu.sumdu.personnel.exception.ValidationException;

/**
 * Login window: connects to the database with the user's login and password.
 */
public class LoginController {
    private static final int MAX_PORT = 65535;

    private final BackgroundRunner runner;
    private final Consumer<Database> onConnected;

    @FXML private Node form;
    @FXML private TextField hostField;
    @FXML private TextField portField;
    @FXML private TextField databaseField;
    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    LoginController(BackgroundRunner runner, Consumer<Database> onConnected) {
        this.runner = runner;
        this.onConnected = onConnected;
    }

    @FXML
    private void connect() {
        try {
            ConnectionSettings settings = readSettings();
            String login = required(loginField, "Логін");
            String password = passwordField.getText();
            form.setDisable(true);
            messageLabel.setText("З'єднання…");
            runner.run(() -> Database.connect(settings, login, password), onConnected, this::showFailure);
        } catch (ValidationException e) {
            messageLabel.setText(e.getMessage());
        }
    }

    private void showFailure(Throwable error) {
        form.setDisable(false);
        passwordField.clear();
        passwordField.requestFocus();
        messageLabel.setText(Messages.describe(error));
    }

    private ConnectionSettings readSettings() {
        String host = required(hostField, "Сервер");
        String port = required(portField, "Порт");
        String database = required(databaseField, "База даних");
        if (!host.matches("[\\p{Alnum}.-]+") || !database.matches("[\\p{L}\\p{N}_-]+")) {
            throw new ValidationException("Назва сервера або бази даних містить недопустимі символи.");
        }
        if (!port.matches("[0-9]{1,5}") || Integer.parseInt(port) < 1 || Integer.parseInt(port) > MAX_PORT) {
            throw new ValidationException("Порт має бути числом від 1 до " + MAX_PORT + ".");
        }
        return new ConnectionSettings(host, Integer.parseInt(port), database);
    }

    private static String required(TextField field, String name) {
        String text = Formats.optionalText(field.getText());
        if (text == null) {
            throw new ValidationException("Поле «" + name + "» обов'язкове.");
        }
        return text;
    }
}
