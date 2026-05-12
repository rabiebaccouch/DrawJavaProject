package util;

import singleton.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates all required SQLite tables on first launch (idempotent – safe to
 * call multiple times thanks to {@code CREATE TABLE IF NOT EXISTS}).
 */
public final class DatabaseInitializer {

    private DatabaseInitializer() {}

    private static final String CREATE_DRAWINGS = """
            CREATE TABLE IF NOT EXISTS drawings (
                id         INTEGER PRIMARY KEY AUTOINCREMENT,
                name       TEXT    NOT NULL,
                file_path  TEXT,
                created_at TEXT    NOT NULL,
                updated_at TEXT    NOT NULL
            );
            """;

    private static final String CREATE_SHAPES = """
            CREATE TABLE IF NOT EXISTS shapes (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                drawing_id  INTEGER NOT NULL,
                type        TEXT    NOT NULL,
                x1          REAL    NOT NULL,
                y1          REAL    NOT NULL,
                x2          REAL    NOT NULL,
                y2          REAL    NOT NULL,
                translate_x REAL    NOT NULL DEFAULT 0,
                translate_y REAL    NOT NULL DEFAULT 0,
                fill_color  TEXT,
                stroke_color TEXT,
                thickness   REAL    NOT NULL DEFAULT 1,
                FOREIGN KEY (drawing_id) REFERENCES drawings(id) ON DELETE CASCADE
            );
            """;

    private static final String CREATE_LOGS = """
            CREATE TABLE IF NOT EXISTS logs (
                id        INTEGER PRIMARY KEY AUTOINCREMENT,
                timestamp TEXT    NOT NULL,
                action    TEXT    NOT NULL,
                details   TEXT
            );
            """;

    /** Initialise all application tables. Called once at start-up. */
    public static void initialize() {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(CREATE_DRAWINGS);
            stmt.execute(CREATE_SHAPES);
            stmt.execute(CREATE_LOGS);
            System.out.println("[DB] Schema initialised successfully.");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialise database schema.", e);
        }
    }
}
