package dao;

import model.LogEntry;

import java.util.List;

/**
 * DAO Pattern – data-access operations for {@link LogEntry} records.
 */
public interface LogDAO {

    /** Insert a new log entry; returns the generated id. */
    long insert(LogEntry entry);

    /** Return the last {@code limit} log entries, newest first. */
    List<LogEntry> findRecent(int limit);
}
