package factory;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;
import model.ShapeData;
import model.ShapeType;

/**
 * Factory Pattern – centralises creation of JavaFX Shape objects.
 *
 * <p>Two creation paths are provided:
 * <ol>
 *   <li>{@link #createShape} – builds a shape from raw mouse coordinates.</li>
 *   <li>{@link #createFromData} – reconstructs a shape from persisted {@link ShapeData}.</li>
 * </ol>
 */
public final class ShapeFactory {

    private ShapeFactory() {}

    /**
     * Create a JavaFX Shape from a drag bounding box.
     *
     * @param type  the desired shape type
     * @param x1    press X
     * @param y1    press Y
     * @param x2    release X
     * @param y2    release Y
     * @return configured JavaFX Shape (no fill/stroke applied yet)
     */
    public static Shape createShape(ShapeType type,
                                    double x1, double y1,
                                    double x2, double y2) {
        double minX  = Math.min(x1, x2);
        double minY  = Math.min(y1, y2);
        double maxX  = Math.max(x1, x2);
        double maxY  = Math.max(y1, y2);
        double w     = maxX - minX;
        double h     = maxY - minY;
        double cx    = (minX + maxX) / 2.0;
        double cy    = (minY + maxY) / 2.0;

        return switch (type) {
            case RECTANGLE -> new Rectangle(minX, minY, Math.max(w, 2), Math.max(h, 2));
            case CIRCLE    -> {
                double r = Math.max(Math.min(w, h) / 2.0, 1);
                yield new Circle(cx, cy, r);
            }
            case ELLIPSE   -> new Ellipse(cx, cy, Math.max(w / 2.0, 1), Math.max(h / 2.0, 1));
            case LINE      -> new Line(x1, y1, x2, y2);
            case TRIANGLE  -> new Polygon(
                    cx, minY,
                    minX, maxY,
                    maxX, maxY
            );
        };
    }

    /**
     * Reconstruct a JavaFX Shape from its persisted {@link ShapeData},
     * applying all stored style properties.
     */
    public static Shape createFromData(ShapeData data) {
        Shape shape = createShape(
                data.getType(),
                data.getX1(), data.getY1(),
                data.getX2(), data.getY2());

        applyStyle(shape, data);

        shape.setTranslateX(data.getTranslateX());
        shape.setTranslateY(data.getTranslateY());
        return shape;
    }

    /**
     * Apply colour and stroke properties from {@link ShapeData} onto a Shape.
     * Called both on creation and when style changes are committed.
     */
    public static void applyStyle(Shape shape, ShapeData data) {
        try {
            String fc = data.getFillColor();
            shape.setFill(fc != null && !fc.isBlank() ? Color.web(fc) : Color.TRANSPARENT);
        } catch (IllegalArgumentException e) {
            shape.setFill(Color.TRANSPARENT);
        }
        try {
            String sc = data.getStrokeColor();
            shape.setStroke(sc != null && !sc.isBlank() ? Color.web(sc) : Color.BLACK);
        } catch (IllegalArgumentException e) {
            shape.setStroke(Color.BLACK);
        }
        shape.setStrokeWidth(Math.max(data.getThickness(), 0.5));
        shape.setStrokeLineCap(StrokeLineCap.ROUND);
    }

    /**
     * Apply default style to a new shape being drawn (before its ShapeData is finalised).
     */
    public static void applyDefault(Shape shape,
                                    Color fill, Color stroke, double thickness) {
        shape.setFill(fill);
        shape.setStroke(stroke);
        shape.setStrokeWidth(thickness);
        shape.setStrokeLineCap(StrokeLineCap.ROUND);
    }

    /** Convert a JavaFX Color to a web-colour hex string. */
    public static String toHex(Color c) {
        if (c == null) return "transparent";
        return String.format("#%02x%02x%02x%02x",
                (int) Math.round(c.getRed()   * 255),
                (int) Math.round(c.getGreen() * 255),
                (int) Math.round(c.getBlue()  * 255),
                (int) Math.round(c.getOpacity()* 255));
    }
}
