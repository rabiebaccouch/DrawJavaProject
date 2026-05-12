package strategy;

import model.LogEntry;

/**
 * Strategy Pattern – logs events to {@code System.out}.
 */
public class ConsoleLoggerStrategy implements LoggerStrategy {

    @Override
    public void log(LogEntry entry) {
        System.out.println("[LOG] " + entry);
    }

    @Override
    public String getName() {
        return "Console";
    }
}
