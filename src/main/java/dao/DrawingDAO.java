package dao;

import model.DrawingData;

import java.util.List;
import java.util.Optional;

/**
 * DAO Pattern – data-access operations for {@link DrawingData} records.
 */
public interface DrawingDAO {

    /** Persist a new drawing; returns the generated id. */
    long insert(DrawingData drawing);

    /** Update name, file_path and updated_at for an existing drawing. */
    void update(DrawingData drawing);

    /** Delete a drawing and its child shapes. */
    void delete(long id);

    /** Find a drawing by primary key. */
    Optional<DrawingData> findById(long id);

    /** Return all drawings ordered by updated_at DESC. */
    List<DrawingData> findAll();
}
