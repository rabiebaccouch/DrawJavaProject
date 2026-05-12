package command;

import javafx.scene.layout.Pane;
import javafx.scene.shape.Shape;
import model.ShapeData;

import java.util.Map;

/**
 * Command that removes a shape from the canvas (undoable).
 */
public class DeleteShapeCommand implements Command {

    private final Pane canvas;
    private final Shape shape;
    private final Map<Shape, ShapeData> shapeMap;
    private final ShapeData data;

    public DeleteShapeCommand(Pane canvas,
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
        canvas.getChildren().remove(shape);
        shapeMap.remove(shape);
    }

    @Override
    public void undo() {
        if (!canvas.getChildren().contains(shape)) {
            canvas.getChildren().add(shape);
        }
        shapeMap.put(shape, data);
    }

    @Override
    public String describe() {
        return "Delete " + data.getType();
    }
}
