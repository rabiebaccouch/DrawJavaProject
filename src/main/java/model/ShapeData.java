package model;

/**
 * Persistent data representation of a geometric shape.
 * Stores bounding-box coordinates plus visual style properties.
 */
public class ShapeData {

    private long   id;
    private long   drawingId;
    private ShapeType type;

    /** Bounding box / control-point coordinates. */
    private double x1, y1, x2, y2;

    /** Translation offsets applied via JavaFX translateX/Y. */
    private double translateX, translateY;

    private String fillColor;
    private String strokeColor;
    private double thickness;

    public ShapeData() {}

    public ShapeData(ShapeType type, double x1, double y1, double x2, double y2,
                     String fillColor, String strokeColor, double thickness) {
        this.type        = type;
        this.x1          = x1;
        this.y1          = y1;
        this.x2          = x2;
        this.y2          = y2;
        this.fillColor   = fillColor;
        this.strokeColor = strokeColor;
        this.thickness   = thickness;
    }

    // ---- Getters & Setters ----

    public long      getId()           { return id; }
    public void      setId(long id)    { this.id = id; }

    public long      getDrawingId()             { return drawingId; }
    public void      setDrawingId(long drawingId) { this.drawingId = drawingId; }

    public ShapeType getType()              { return type; }
    public void      setType(ShapeType t)   { this.type = t; }

    public double getX1() { return x1; }
    public void   setX1(double x1) { this.x1 = x1; }

    public double getY1() { return y1; }
    public void   setY1(double y1) { this.y1 = y1; }

    public double getX2() { return x2; }
    public void   setX2(double x2) { this.x2 = x2; }

    public double getY2() { return y2; }
    public void   setY2(double y2) { this.y2 = y2; }

    public double getTranslateX()             { return translateX; }
    public void   setTranslateX(double tx)    { this.translateX = tx; }

    public double getTranslateY()             { return translateY; }
    public void   setTranslateY(double ty)    { this.translateY = ty; }

    public String getFillColor()              { return fillColor; }
    public void   setFillColor(String c)      { this.fillColor = c; }

    public String getStrokeColor()            { return strokeColor; }
    public void   setStrokeColor(String c)    { this.strokeColor = c; }

    public double getThickness()              { return thickness; }
    public void   setThickness(double t)      { this.thickness = t; }

    @Override
    public String toString() {
        return String.format("ShapeData[%s id=%d drawing=%d (%.0f,%.0f)-(%.0f,%.0f)]",
                type, id, drawingId, x1, y1, x2, y2);
    }
}
