package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Persistent representation of a saved drawing (one drawing → many shapes).
 */
public class DrawingData {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private long         id;
    private String       name;
    private String       filePath;
    private String       createdAt;
    private String       updatedAt;
    private List<ShapeData> shapes = new ArrayList<>();

    public DrawingData() {
        String now = LocalDateTime.now().format(FMT);
        this.createdAt = now;
        this.updatedAt = now;
    }

    public DrawingData(String name) {
        this();
        this.name = name;
    }

    /** Refresh the updatedAt timestamp to now. */
    public void touch() {
        this.updatedAt = LocalDateTime.now().format(FMT);
    }

    // ---- Getters & Setters ----

    public long           getId()                { return id; }
    public void           setId(long id)         { this.id = id; }

    public String         getName()              { return name; }
    public void           setName(String n)      { this.name = n; }

    public String         getFilePath()          { return filePath; }
    public void           setFilePath(String fp) { this.filePath = fp; }

    public String         getCreatedAt()         { return createdAt; }
    public void           setCreatedAt(String s) { this.createdAt = s; }

    public String         getUpdatedAt()         { return updatedAt; }
    public void           setUpdatedAt(String s) { this.updatedAt = s; }

    public List<ShapeData> getShapes()           { return shapes; }
    public void            setShapes(List<ShapeData> s) { this.shapes = s; }

    @Override
    public String toString() { return name + " (id=" + id + ")"; }
}
