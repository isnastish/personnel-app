package ua.edu.sumdu.personnel.ui;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.concurrent.Task;
import ua.edu.sumdu.personnel.exception.StorageException;

/**
 * Runs slow operations outside the JavaFX thread, so that the window does not freeze.
 * There is one worker thread: operations run strictly in turn and never share the connection.
 */
public class BackgroundRunner {
    private static final Logger LOGGER = Logger.getLogger(BackgroundRunner.class.getName());

    private final ExecutorService executor = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "database");
        thread.setDaemon(true);
        return thread;
    });

    /**
     * @param operation slow operation
     * @param onSuccess receives the result in the JavaFX thread
     * @param onError   receives the error in the JavaFX thread
     * @param <T>       type of the result
     */
    public <T> void run(Callable<T> operation, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return operation.call();
            }
        };
        task.setOnSucceeded(event -> onSuccess.accept(task.getValue()));
        task.setOnFailed(event -> onError.accept(task.getException()));
        executor.execute(task);
    }

    /** Runs the last action after all the others and stops the worker thread. */
    void shutdown(ClosingAction lastAction) {
        executor.execute(() -> {
            try {
                lastAction.run();
            } catch (StorageException e) {
                LOGGER.log(Level.WARNING, "Cannot close the connection", e);
            }
        });
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                LOGGER.warning("An operation did not finish in time");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Action performed before the program ends. */
    @FunctionalInterface
    interface ClosingAction {
        void run() throws StorageException;
    }
}
