package ua.edu.sumdu.personnel.ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ua.edu.sumdu.personnel.dao.Database;
import ua.edu.sumdu.personnel.exchange.JsonPersonnelFile;
import ua.edu.sumdu.personnel.service.PersonnelService;

/**
 * JavaFX application: shows the login window, then the main window.
 */
public class PersonnelApplication extends Application {
    private static final Logger LOGGER = Logger.getLogger(PersonnelApplication.class.getName());
    private static final Path LOG_FOLDER = Path.of("logs");

    private final BackgroundRunner runner = new BackgroundRunner();
    private Stage stage;
    private Database database;

    @Override
    public void init() {
        configureLogging();
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        stage = primaryStage;
        showLogin();
    }

    /** Closes the connection after the operations that are still running. */
    @Override
    public void stop() {
        runner.shutdown(() -> {
            if (database != null) {
                database.close();
            }
        });
    }

    private void showLogin() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("login.fxml"));
        loader.setController(new LoginController(runner, this::showMain));
        this.show(loader.load(), "Database login");
        stage.setResizable(false);
    }

    private void showMain(Database openDatabase) {
        database = openDatabase;
        PersonnelService service = new PersonnelService(openDatabase, new JsonPersonnelFile());
        FXMLLoader loader = new FXMLLoader(getClass().getResource("main.fxml"));
        loader.setController(new MainController(service, runner));
        try {
            stage.hide();
            stage.setResizable(true);
            show(loader.load(), "Personnel records");
            stage.setMinWidth(1000);
            stage.setMinHeight(500);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load main.fxml", e);
        }
    }

    private void show(Parent root, String title) {
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle(title);
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.show();
    }

    private static void configureLogging() {
        try {
            Files.createDirectories(LOG_FOLDER);
            FileHandler handler = new FileHandler(LOG_FOLDER.resolve("personnel.log").toString(), true);
            handler.setEncoding("UTF-8");
            handler.setFormatter(new SimpleFormatter());
            Logger.getLogger("ua.edu.sumdu.personnel").addHandler(handler);
        } catch (IOException e) {
            // The program can work without the log file.
            LOGGER.log(Level.WARNING, "Cannot create the log file", e);
        }
    }
}
