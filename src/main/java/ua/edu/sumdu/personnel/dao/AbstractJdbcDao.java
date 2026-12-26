package ua.edu.sumdu.personnel.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import ua.edu.sumdu.personnel.exception.StorageException;

/**
 * Common code for executing SQL with parameters. All values are passed through {@link PreparedStatement}.
 */
abstract class AbstractJdbcDao {
    private final Database database;

    protected AbstractJdbcDao(Database database) {
        this.database = database;
    }

    /** Executes SELECT (or a command with RETURNING) and converts every row to an object. */
    protected <T> List<T> query(String sql, RowMapper<T> mapper, Object... parameters) throws StorageException {
        try (PreparedStatement statement = prepare(sql, parameters);
             ResultSet rows = statement.executeQuery()) {
            List<T> result = new ArrayList<>();
            while (rows.next()) {
                result.add(mapper.map(rows));
            }
            return result;
        } catch (SQLException e) {
            throw SqlErrorTranslator.translate(e);
        }
    }

    /** Executes INSERT, UPDATE or DELETE and returns the number of changed rows. */
    protected int execute(String sql, Object... parameters) throws StorageException {
        try (PreparedStatement statement = prepare(sql, parameters)) {
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw SqlErrorTranslator.translate(e);
        }
    }

    /** Same as {@link #execute}, but reports an error if the row no longer exists. */
    protected void executeForExisting(String sql, Object... parameters) throws StorageException {
        if (execute(sql, parameters) == 0) {
            throw new StorageException("Record not found. It may have already been deleted.");
        }
    }

    private PreparedStatement prepare(String sql, Object... parameters) throws SQLException {
        PreparedStatement statement = database.getConnection().prepareStatement(sql);
        try {
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            return statement;
        } catch (SQLException e) {
            statement.close();
            throw e;
        }
    }

    /**
     * Converts the current row of a result to an object.
     *
     * @param <T> type of the object
     */
    @FunctionalInterface
    protected interface RowMapper<T> {
        T map(ResultSet row) throws SQLException;
    }
}
