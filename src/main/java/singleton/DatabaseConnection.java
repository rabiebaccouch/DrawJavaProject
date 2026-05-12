package singleton;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton Pattern – provides a single shared SQLite {@link Connection}.
 *
 * <p>Thread-safety is guaranteed by the {@code synchronized} accessor.
 * The database file {@code drawfx.db} is created in the working directory.
 */
public final class DatabaseConnection {

    private static final String DB_URL = "jdbc:sqlite:drawfx.db";

    private static DatabaseConnection instance;

    private final Connection connection;

    private DatabaseConnection() {
        try {
            // Ensure the SQLite JDBC driver is loaded
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            // Enable WAL mode for better concurrency
            connection.createStatement().execute("PRAGMA journal_mode=WAL;");
            connection.createStatement().execute("PRAGMA foreign_keys=ON;");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                    "SQLite JDBC driver not found on classpath.", e);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Unable to open SQLite database at " + DB_URL, e);
        }
    }

    /**
     * Returns the sole {@link DatabaseConnection} instance, creating it on
     * first call.
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /** Returns the live JDBC connection. */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Close the underlying connection and reset the singleton so it can be
     * re-opened on the next call to {@link #getInstance()}.
     */
    public static synchronized void close() {
        if (instance != null) {
            try {
                instance.connection.close();
            } catch (SQLException ignored) {}
            instance = null;
        }
    }
}
