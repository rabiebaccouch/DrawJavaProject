package dao;

import model.ShapeData;

import java.util.List;

/**
 * DAO Pattern – data-access operations for {@link ShapeData} records.
 */
public interface ShapeDAO {

    /** Persist a new shape; returns the generated id. */
    long insert(ShapeData shape);

    /** Update all mutable fields of a shape. */
    void update(ShapeData shape);

    /** Delete a single shape by primary key. */
    void delete(long id);

    /** Delete all shapes that belong to a given drawing. */
    void deleteByDrawingId(long drawingId);

    /** Return all shapes for the given drawing, ordered by id ASC. */
    List<ShapeData> findByDrawingId(long drawingId);
}
