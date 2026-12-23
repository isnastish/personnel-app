package ua.edu.sumdu.personnel.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import ua.edu.sumdu.personnel.exception.StorageException;

/**
 * Connection to PostgreSQL that is open from the user's login until the program ends.
 */
public final class Database implements AutoCloseable {
    private static final String TIMEOUT_SECONDS = "5";

    private final Connection connection;

    private Database(Connection connection) {
        this.connection = connection;
    }

    /**
     * Connects to the database on behalf of the user.
     *
     * @param settings address of the database
     * @param login    PostgreSQL role
     * @param password password of the role; it is not stored anywhere
     * @return open database
     * @throws StorageException if the server is unavailable or the login is rejected
     */
    public static Database connect(ConnectionSettings settings, String login, String password)
            throws StorageException {
        Properties properties = new Properties();
        properties.setProperty("user", login);
        properties.setProperty("password", password);
        properties.setProperty("connectTimeout", TIMEOUT_SECONDS);
        properties.setProperty("loginTimeout", TIMEOUT_SECONDS);
        try {
            return new Database(DriverManager.getConnection(settings.toUrl(), properties));
        } catch (SQLException e) {
            throw SqlErrorTranslator.translate(e);
        }
    }

    Connection getConnection() {
        return connection;
    }

    /**
     * Performs several operations as one: either all of them are saved or none.
     *
     * @param work operations to perform
     * @param <T>  type of the result
     * @return result of the operations
     * @throws StorageException if any operation fails; the changes are cancelled
     */
    public <T> T inTransaction(TransactionalWork<T> work) throws StorageException {
        try {
            connection.setAutoCommit(false);
            try {
                T result = work.execute();
                connection.commit();
                return result;
            } catch (StorageException | SQLException | RuntimeException e) {
                rollback(e);
                throw e;
            } finally {
                restoreAutoCommit();
            }
        } catch (SQLException e) {
            throw SqlErrorTranslator.translate(e);
        }
    }

    private void rollback(Exception reason) {
        try {
            connection.rollback();
        } catch (SQLException e) {
            // Keep the original error as the main one.
            reason.addSuppressed(e);
        }
    }

    private void restoreAutoCommit() throws SQLException {
        // A closed connection would throw here and hide the original error.
        if (!connection.isClosed()) {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public void close() throws StorageException {
        try {
            connection.close();
        } catch (SQLException e) {
            throw SqlErrorTranslator.translate(e);
        }
    }

    /**
     * Operations performed in one transaction.
     *
     * @param <T> type of the result
     */
    @FunctionalInterface
    public interface TransactionalWork<T> {
        T execute() throws StorageException;
    }
}
