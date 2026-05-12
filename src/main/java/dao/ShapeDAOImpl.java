package dao;

import model.ShapeData;
import model.ShapeType;
import singleton.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO Pattern – SQLite implementation of {@link ShapeDAO}.
 */
public class ShapeDAOImpl implements ShapeDAO {

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public long insert(ShapeData shape) {
        String sql = """
                INSERT INTO shapes
                  (drawing_id, type, x1, y1, x2, y2,
                   translate_x, translate_y, fill_color, stroke_color, thickness)
                VALUES (?,?,?,?,?,?,?,?,?,?,?)
                """;
        try (PreparedStatement ps = conn().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, shape.getDrawingId());
            ps.setString(2, shape.getType().name());
            ps.setDouble(3, shape.getX1());
            ps.setDouble(4, shape.getY1());
            ps.setDouble(5, shape.getX2());
            ps.setDouble(6, shape.getY2());
            ps.setDouble(7, shape.getTranslateX());
            ps.setDouble(8, shape.getTranslateY());
            ps.setString(9, shape.getFillColor());
            ps.setString(10, shape.getStrokeColor());
            ps.setDouble(11, shape.getThickness());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    shape.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("ShapeDAO.insert failed", e);
        }
        return -1;
    }

    @Override
    public void update(ShapeData shape) {
        String sql = """
                UPDATE shapes SET
                  x1=?, y1=?, x2=?, y2=?,
                  translate_x=?, translate_y=?,
                  fill_color=?, stroke_color=?, thickness=?
                WHERE id=?
                """;
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setDouble(1, shape.getX1());
            ps.setDouble(2, shape.getY1());
            ps.setDouble(3, shape.getX2());
            ps.setDouble(4, shape.getY2());
            ps.setDouble(5, shape.getTranslateX());
            ps.setDouble(6, shape.getTranslateY());
            ps.setString(7, shape.getFillColor());
            ps.setString(8, shape.getStrokeColor());
            ps.setDouble(9, shape.getThickness());
            ps.setLong(10, shape.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("ShapeDAO.update failed", e);
        }
    }

    @Override
    public void delete(long id) {
        try (PreparedStatement ps = conn().prepareStatement(
                "DELETE FROM shapes WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("ShapeDAO.delete failed", e);
        }
    }

    @Override
    public void deleteByDrawingId(long drawingId) {
        try (PreparedStatement ps = conn().prepareStatement(
                "DELETE FROM shapes WHERE drawing_id=?")) {
            ps.setLong(1, drawingId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("ShapeDAO.deleteByDrawingId failed", e);
        }
    }

    @Override
    public List<ShapeData> findByDrawingId(long drawingId) {
        String sql = "SELECT * FROM shapes WHERE drawing_id=? ORDER BY id ASC";
        List<ShapeData> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, drawingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("ShapeDAO.findByDrawingId failed", e);
        }
        return list;
    }

    private ShapeData map(ResultSet rs) throws SQLException {
        ShapeData s = new ShapeData();
        s.setId(rs.getLong("id"));
        s.setDrawingId(rs.getLong("drawing_id"));
        s.setType(ShapeType.valueOf(rs.getString("type")));
        s.setX1(rs.getDouble("x1"));
        s.setY1(rs.getDouble("y1"));
        s.setX2(rs.getDouble("x2"));
        s.setY2(rs.getDouble("y2"));
        s.setTranslateX(rs.getDouble("translate_x"));
        s.setTranslateY(rs.getDouble("translate_y"));
        s.setFillColor(rs.getString("fill_color"));
        s.setStrokeColor(rs.getString("stroke_color"));
        s.setThickness(rs.getDouble("thickness"));
        return s;
    }
}
