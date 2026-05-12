package strategy;

import model.LogEntry;

/**
 * Strategy Pattern – defines the contract for all logging strategies.
 *
 * <p>Concrete implementations:
 * <ul>
 *   <li>{@link ConsoleLoggerStrategy}</li>
 *   <li>{@link FileLoggerStrategy}</li>
 *   <li>{@link DatabaseLoggerStrategy}</li>
 * </ul>
 */
public interface LoggerStrategy {

    /**
     * Log the given entry according to the strategy's output target.
     *
     * @param entry the auditable event to record
     */
    void log(LogEntry entry);

    /** Human-readable name shown in the UI combo-box. */
    String getName();
}
