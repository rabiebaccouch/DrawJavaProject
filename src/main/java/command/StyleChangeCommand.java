package command;

import factory.ShapeFactory;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;
import model.ShapeData;

/**
 * Command that changes visual style (fill, stroke colour, thickness) of a shape.
 */
public class StyleChangeCommand implements Command {

    private final Shape shape;
    private final ShapeData data;

    // --- new values ---
    private final String newFill;
    private final String newStroke;
    private final double newThickness;

    // --- old values (for undo) ---
    private final String oldFill;
    private final String oldStroke;
    private final double oldThickness;

    public StyleChangeCommand(Shape shape, ShapeData data,
                              String newFill, String newStroke, double newThickness) {
        this.shape        = shape;
        this.data         = data;
        this.newFill      = newFill;
        this.newStroke    = newStroke;
        this.newThickness = newThickness;
        // snapshot current state
        this.oldFill      = data.getFillColor();
        this.oldStroke    = data.getStrokeColor();
        this.oldThickness = data.getThickness();
    }

    @Override
    public void execute() {
        data.setFillColor(newFill);
        data.setStrokeColor(newStroke);
        data.setThickness(newThickness);
        ShapeFactory.applyStyle(shape, data);
    }

    @Override
    public void undo() {
        data.setFillColor(oldFill);
        data.setStrokeColor(oldStroke);
        data.setThickness(oldThickness);
        ShapeFactory.applyStyle(shape, data);
    }

    @Override
    public String describe() {
        return "Style change on " + data.getType();
    }
}
