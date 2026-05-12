package command;

import javafx.scene.layout.Pane;
import javafx.scene.shape.Shape;
import model.ShapeData;

import java.util.Map;

/**
 * Command that adds a new shape to the canvas.
 */
public class AddShapeCommand implements Command {

    private final Pane canvas;
    private final Shape shape;
    private final Map<Shape, ShapeData> shapeMap;
    private final ShapeData data;

    public AddShapeCommand(Pane canvas,
                           Shape shape,
                           Map<Shape, ShapeData> shapeMap,
                           ShapeData data) {
        this.canvas   = canvas;
        this.shape    = shape;
        this.shapeMap = shapeMap;
        this.data     = data;
    }

    @Override
    public void execute() {
        if (!canvas.getChildren().contains(shape)) {
            canvas.getChildren().add(shape);
        }
        shapeMap.put(shape, data);
    }

    @Override
    public void undo() {
        canvas.getChildren().remove(shape);
        shapeMap.remove(shape);
    }

    @Override
    public String describe() {
        return "Add " + data.getType();
    }
}
