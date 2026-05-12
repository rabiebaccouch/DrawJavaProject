package dao;

import model.LogEntry;
import singleton.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO Pattern – SQLite implementation of {@link LogDAO}.
 */
public class LogDAOImpl implements LogDAO {

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public long insert(LogEntry entry) {
        String sql = "INSERT INTO logs (timestamp, action, details) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entry.getTimestamp());
            ps.setString(2, entry.getAction());
            ps.setString(3, entry.getDetails());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    entry.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("LogDAO.insert failed", e);
        }
        return -1;
    }

    @Override
    public List<LogEntry> findRecent(int limit) {
        String sql = "SELECT * FROM logs ORDER BY id DESC LIMIT ?";
        List<LogEntry> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LogEntry e = new LogEntry();
                    e.setId(rs.getLong("id"));
                    e.setTimestamp(rs.getString("timestamp"));
                    e.setAction(rs.getString("action"));
                    e.setDetails(rs.getString("details"));
                    list.add(e);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("LogDAO.findRecent failed", e);
        }
        return list;
    }
}
