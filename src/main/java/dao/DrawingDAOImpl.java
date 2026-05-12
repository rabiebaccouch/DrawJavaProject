package dao;

import model.DrawingData;
import singleton.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO Pattern – SQLite implementation of {@link DrawingDAO}.
 */
public class DrawingDAOImpl implements DrawingDAO {

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public long insert(DrawingData drawing) {
        String sql = "INSERT INTO drawings (name, file_path, created_at, updated_at) "
                   + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, drawing.getName());
            ps.setString(2, drawing.getFilePath());
            ps.setString(3, drawing.getCreatedAt());
            ps.setString(4, drawing.getUpdatedAt());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    drawing.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("DrawingDAO.insert failed", e);
        }
        return -1;
    }

    @Override
    public void update(DrawingData drawing) {
        drawing.touch();
        String sql = "UPDATE drawings SET name=?, file_path=?, updated_at=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, drawing.getName());
            ps.setString(2, drawing.getFilePath());
            ps.setString(3, drawing.getUpdatedAt());
            ps.setLong(4, drawing.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("DrawingDAO.update failed", e);
        }
    }

    @Override
    public void delete(long id) {
        try (PreparedStatement ps = conn().prepareStatement(
                "DELETE FROM drawings WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("DrawingDAO.delete failed", e);
        }
    }

    @Override
    public Optional<DrawingData> findById(long id) {
        String sql = "SELECT * FROM drawings WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("DrawingDAO.findById failed", e);
        }
        return Optional.empty();
    }

    @Override
    public List<DrawingData> findAll() {
        String sql = "SELECT * FROM drawings ORDER BY updated_at DESC";
        List<DrawingData> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DrawingDAO.findAll failed", e);
        }
        return list;
    }

    private DrawingData map(ResultSet rs) throws SQLException {
        DrawingData d = new DrawingData();
        d.setId(rs.getLong("id"));
        d.setName(rs.getString("name"));
        d.setFilePath(rs.getString("file_path"));
        d.setCreatedAt(rs.getString("created_at"));
        d.setUpdatedAt(rs.getString("updated_at"));
        return d;
    }
}
