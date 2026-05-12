package strategy;

import model.LogEntry;

/**
 * Strategy Pattern – Context class that delegates logging to the active strategy.
 * The strategy can be changed at runtime via {@link #setStrategy(LoggerStrategy)}.
 */
public class LoggerContext {

    private LoggerStrategy strategy;

    public LoggerContext() {
        // Default strategy: console
        this.strategy = new ConsoleLoggerStrategy();
    }

    public LoggerContext(LoggerStrategy strategy) {
        this.strategy = strategy;
    }

    /** Swap the logging strategy at runtime. */
    public void setStrategy(LoggerStrategy strategy) {
        this.strategy = strategy;
    }

    public LoggerStrategy getStrategy() {
        return strategy;
    }

    /** Create a log entry and delegate to the current strategy. */
    public void log(String action, String details) {
        strategy.log(new LogEntry(action, details));
    }

    /** Convenience overload that logs a bare message. */
    public void log(String action) {
        log(action, "");
    }
}
