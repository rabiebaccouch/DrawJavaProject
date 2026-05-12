package strategy;

import model.LogEntry;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Strategy Pattern – logs events to {@code logs/application.log}.
 * Creates the {@code logs/} directory automatically if it is absent.
 */
public class FileLoggerStrategy implements LoggerStrategy {

    private static final Path LOG_DIR  = Paths.get("logs");
    private static final Path LOG_FILE = LOG_DIR.resolve("application.log");

    public FileLoggerStrategy() {
        try {
            if (!Files.exists(LOG_DIR)) {
                Files.createDirectories(LOG_DIR);
            }
        } catch (IOException e) {
            System.err.println("FileLoggerStrategy: cannot create logs/ directory – " + e.getMessage());
        }
    }

    @Override
    public void log(LogEntry entry) {
        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(LOG_FILE.toFile(), true))) {
            bw.write(entry.toString());
            bw.newLine();
        } catch (IOException e) {
            System.err.println("FileLoggerStrategy: write failed – " + e.getMessage());
        }
    }

    @Override
    public String getName() {
        return "File (logs/application.log)";
    }
}
