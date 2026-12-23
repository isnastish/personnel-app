package ua.edu.sumdu.personnel.ui;

import java.io.IOException;
import java.util.concurrent.Callable;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.stage.Window;
import ua.edu.sumdu.personnel.exception.StorageException;
import ua.edu.sumdu.personnel.exception.ValidationException;
import ua.edu.sumdu.personnel.model.Entity;

/**
 * Base class of the windows for adding and editing objects.
 * If saving fails, the window stays open, so the user does not lose the entered data.
 *
 * @param <T> type of the object
 */
abstract class EntityDialog<T extends Entity> {
    private static final ButtonType SAVE = new ButtonType("Зберегти", ButtonData.OK_DONE);

    private final BackgroundRunner runner;
    private final Saver<T> saver;
    private final Dialog<Boolean> dialog = new Dialog<>();

    @FXML private Node form;
    @FXML private Label messageLabel;

    EntityDialog(BackgroundRunner runner, Saver<T> saver) {
        this.runner = runner;
        this.saver = saver;
    }

    /** Creates an object from the fields of the form. */
    protected abstract T readForm();

    /**
     * Shows the window and waits until it is closed.
     *
     * @return {@code true} if the object was saved
     */
    boolean showAndWait(Window owner, String title, String fxml) {
        FXMLLoader loader = new FXMLLoader(EntityDialog.class.getResource(fxml));
        loader.setController(this);
        try {
            dialog.getDialogPane().setContent(loader.load());
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load " + fxml, e);
        }
        dialog.initOwner(owner);
        dialog.setTitle(title);
        dialog.getDialogPane().getStylesheets().addAll(owner.getScene().getStylesheets());
        dialog.getDialogPane().getButtonTypes().setAll(SAVE, Messages.CANCEL);
        dialog.getDialogPane().lookupButton(SAVE).addEventFilter(ActionEvent.ACTION, this::save);
        dialog.setResultConverter(button -> false);
        return dialog.showAndWait().orElse(false);
    }

    private void save(ActionEvent event) {
        // Keep the window open until the object is saved.
        event.consume();
        try {
            T entity = readForm();
            setBusy(true);
            Callable<Boolean> operation = () -> {
                saver.save(entity);
                return true;
            };
            runner.run(operation, dialog::setResult, this::showFailure);
        } catch (ValidationException e) {
            showFailure(e);
        }
    }

    private void showFailure(Throwable error) {
        setBusy(false);
        messageLabel.setText(Messages.describe(error));
        dialog.getDialogPane().getScene().getWindow().sizeToScene();
    }

    private void setBusy(boolean busy) {
        form.setDisable(busy);
        dialog.getDialogPane().lookupButton(SAVE).setDisable(busy);
    }

    /**
     * Saves an object.
     *
     * @param <T> type of the object
     */
    @FunctionalInterface
    interface Saver<T> {
        void save(T entity) throws StorageException;
    }
}
