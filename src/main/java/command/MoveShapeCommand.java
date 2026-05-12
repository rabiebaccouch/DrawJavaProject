package command;

import javafx.scene.shape.Shape;
import model.ShapeData;

/**
 * Command that translates a shape by (deltaX, deltaY).
 * Uses JavaFX translateX/Y so it works uniformly for all shape subclasses.
 */
public class MoveShapeCommand implements Command {

    private final Shape shape;
    private final ShapeData data;
    private final double deltaX;
    private final double deltaY;

    public MoveShapeCommand(Shape shape, ShapeData data,
                            double deltaX, double deltaY) {
        this.shape  = shape;
        this.data   = data;
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    @Override
    public void execute() {
        shape.setTranslateX(shape.getTranslateX() + deltaX);
        shape.setTranslateY(shape.getTranslateY() + deltaY);
        data.setTranslateX(data.getTranslateX() + deltaX);
        data.setTranslateY(data.getTranslateY() + deltaY);
    }

    @Override
    public void undo() {
        shape.setTranslateX(shape.getTranslateX() - deltaX);
        shape.setTranslateY(shape.getTranslateY() - deltaY);
        data.setTranslateX(data.getTranslateX() - deltaX);
        data.setTranslateY(data.getTranslateY() - deltaY);
    }

    @Override
    public String describe() {
        return String.format("Move %s by (%.0f, %.0f)", data.getType(), deltaX, deltaY);
    }
}
