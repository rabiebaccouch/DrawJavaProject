package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Represents a single auditable action logged by the application. */
public class LogEntry {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private long   id;
    private String timestamp;
    private String action;
    private String details;

    public LogEntry() {
        this.timestamp = LocalDateTime.now().format(FMT);
    }

    public LogEntry(String action, String details) {
        this();
        this.action  = action;
        this.details = details;
    }

    // ---- Getters & Setters ----

    public long   getId()            { return id; }
    public void   setId(long id)     { this.id = id; }

    public String getTimestamp()     { return timestamp; }
    public void   setTimestamp(String ts) { this.timestamp = ts; }

    public String getAction()        { return action; }
    public void   setAction(String a){ this.action = a; }

    public String getDetails()       { return details; }
    public void   setDetails(String d){ this.details = d; }

    @Override
    public String toString() {
        return String.format("[%s] %s – %s", timestamp, action, details);
    }
}
