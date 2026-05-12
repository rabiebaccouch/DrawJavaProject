package strategy;

import dao.LogDAO;
import dao.LogDAOImpl;
import model.LogEntry;

/**
 * Strategy Pattern – persists log entries to the {@code logs} table in SQLite.
 */
public class DatabaseLoggerStrategy implements LoggerStrategy {

    private final LogDAO logDAO = new LogDAOImpl();

    @Override
    public void log(LogEntry entry) {
        try {
            logDAO.insert(entry);
        } catch (Exception e) {
            System.err.println("DatabaseLoggerStrategy: insert failed – " + e.getMessage());
        }
    }

    @Override
    public String getName() {
        return "Database (SQLite)";
    }
}
