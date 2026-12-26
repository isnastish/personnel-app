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
            String login = required(loginField, "Login");
            String password = passwordField.getText();
            form.setDisable(true);
            messageLabel.setText("Connecting…");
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
        String host = required(hostField, "Server");
        String port = required(portField, "Port");
        String database = required(databaseField, "Database");
        if (!host.matches("[\\p{Alnum}.-]+") || !database.matches("[\\p{L}\\p{N}_-]+")) {
            throw new ValidationException("The server or database name has characters that are not allowed.");
        }
        if (!port.matches("[0-9]{1,5}") || Integer.parseInt(port) < 1 || Integer.parseInt(port) > MAX_PORT) {
            throw new ValidationException("Port must be a number from 1 to " + MAX_PORT + ".");
        }
        return new ConnectionSettings(host, Integer.parseInt(port), database);
    }

    private static String required(TextField field, String name) {
        String text = Formats.optionalText(field.getText());
        if (text == null) {
            throw new ValidationException(name + " is required.");
        }
        return text;
    }
}
