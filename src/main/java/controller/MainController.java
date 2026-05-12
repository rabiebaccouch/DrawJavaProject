package controller;

import command.*;
import dao.*;
import factory.ShapeFactory;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Bounds;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import model.*;
import strategy.*;

import java.net.URL;
import java.util.*;

/**
 * MVC Controller – wires the FXML view to the application logic.
 *
 * <p>Design patterns in use:
 * <ul>
 *   <li><b>Command</b> – every mutation goes through {@link CommandHistory}</li>
 *   <li><b>Factory</b> – shapes are created by {@link ShapeFactory}</li>
 *   <li><b>Strategy</b> – logging delegated to {@link LoggerContext}</li>
 *   <li><b>DAO</b> – persistence via {@link DrawingDAO} / {@link ShapeDAO}</li>
 * </ul>
 */
public class MainController implements Initializable {

    // ---- FXML bindings (canvas & scroll) ----
    @FXML private Pane       drawingCanvas;
    @FXML private ScrollPane canvasScroll;

    // ---- FXML bindings (toolbar) ----
    @FXML private ColorPicker     fillColorPicker;
    @FXML private ColorPicker     strokeColorPicker;
    @FXML private ComboBox<Double> thicknessCombo;
    @FXML private ToggleButton    selectModeBtn;

    // ---- FXML bindings (shape palette) ----
    @FXML private ToggleButton rectBtn;
    @FXML private ToggleButton circleBtn;
    @FXML private ToggleButton lineBtn;
    @FXML private ToggleButton triangleBtn;
    @FXML private ToggleButton ellipseBtn;

    // ---- FXML bindings (bottom bar) ----
    @FXML private ComboBox<String> loggerCombo;
    @FXML private Label            statusLabel;
    @FXML private Label            coordsLabel;

    // ---- Application state ----
    private ShapeType              currentShapeType = ShapeType.RECTANGLE;
    private boolean                selectMode       = false;
    private final Map<Shape, ShapeData> shapeMap    = new LinkedHashMap<>();
    private final CommandHistory   history          = new CommandHistory();
    private final LoggerContext    logger           = new LoggerContext();

    // ---- DAOs ----
    private final DrawingDAO drawingDAO = new DrawingDAOImpl();
    private final ShapeDAO   shapeDAO   = new ShapeDAOImpl();

    // ---- Current drawing metadata ----
    private DrawingData currentDrawing = null;
    private boolean     isDirty        = false;

    // ---- Draw-mode interaction ----
    private double pressX, pressY;
    private Shape  previewShape;

    // ---- Select-mode interaction ----
    private Shape     selectedShape  = null;
    private Rectangle selectionOverlay;   // animated dashed border
    private double    dragLastX, dragLastY;
    private double    totalDeltaX, totalDeltaY;
    private boolean   wasDragged     = false;

    // =========================================================
    //  INITIALISATION
    // =========================================================

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupPalette();
        setupComboBoxes();
        setupDefaults();
        setupSelectionOverlay();
    }

    private void setupPalette() {
        ToggleGroup g = new ToggleGroup();
        rectBtn.setToggleGroup(g);
        circleBtn.setToggleGroup(g);
        lineBtn.setToggleGroup(g);
        triangleBtn.setToggleGroup(g);
        ellipseBtn.setToggleGroup(g);
        rectBtn.setSelected(true);

        g.selectedToggleProperty().addListener((obs, old, next) -> {
            if (next instanceof ToggleButton tb && tb.getUserData() != null) {
                currentShapeType = ShapeType.valueOf((String) tb.getUserData());
                selectMode = false;
                selectModeBtn.setSelected(false);
                drawingCanvas.setCursor(Cursor.CROSSHAIR);
                setStatus("Draw: " + currentShapeType);
                logger.log("SHAPE_SELECT", currentShapeType.name());
            }
        });
    }

    private void setupComboBoxes() {
        thicknessCombo.getItems().addAll(0.5, 1.0, 2.0, 3.0, 5.0, 8.0, 12.0);
        thicknessCombo.setValue(2.0);

        loggerCombo.getItems().addAll("Console", "File", "Database");
        loggerCombo.setValue("Console");
    }

    private void setupDefaults() {
        fillColorPicker.setValue(Color.TRANSPARENT);
        strokeColorPicker.setValue(Color.BLACK);
        drawingCanvas.setCursor(Cursor.CROSSHAIR);
        setStatus("Ready – select a shape and draw on the canvas");
    }

    private void setupSelectionOverlay() {
        selectionOverlay = new Rectangle();
        selectionOverlay.setFill(Color.TRANSPARENT);
        selectionOverlay.setStroke(Color.DODGERBLUE);
        selectionOverlay.setStrokeWidth(1.5);
        selectionOverlay.getStrokeDashArray().addAll(7.0, 4.0);
        selectionOverlay.setMouseTransparent(true);
        selectionOverlay.setVisible(false);
        drawingCanvas.getChildren().add(selectionOverlay);
    }

    // =========================================================
    //  CANVAS MOUSE EVENTS
    // =========================================================

    @FXML
    private void onCanvasMousePressed(MouseEvent e) {
        double x = e.getX(), y = e.getY();
        pressX = x; pressY = y;
        updateCoords(x, y);

        if (selectMode) handleSelectionPress(x, y);
        else            startPreview(x, y);
    }

    @FXML
    private void onCanvasMouseDragged(MouseEvent e) {
        double x = e.getX(), y = e.getY();
        updateCoords(x, y);

        if (selectMode) handleSelectionDrag(x, y);
        else            updatePreview(x, y);
    }

    @FXML
    private void onCanvasMouseReleased(MouseEvent e) {
        if (selectMode) handleSelectionRelease();
        else            finalizeShape(pressX, pressY, e.getX(), e.getY());
    }

    @FXML
    private void onCanvasMouseMoved(MouseEvent e) {
        updateCoords(e.getX(), e.getY());
    }

    // =========================================================
    //  DRAW MODE
    // =========================================================

    private void startPreview(double x, double y) {
        if (previewShape != null) drawingCanvas.getChildren().remove(previewShape);
        previewShape = ShapeFactory.createShape(currentShapeType, x, y, x + 2, y + 2);
        ShapeFactory.applyDefault(previewShape,
                fillColorPicker.getValue(),
                strokeColorPicker.getValue(),
                thicknessCombo.getValue());
        previewShape.setOpacity(0.4);
        previewShape.setMouseTransparent(true);
        drawingCanvas.getChildren().add(previewShape);
        selectionOverlay.toFront();
    }

    private void updatePreview(double x, double y) {
        if (previewShape == null) return;
        reshapeNode(previewShape, pressX, pressY, x, y);
    }

    private void finalizeShape(double x1, double y1, double x2, double y2) {
        if (previewShape != null) {
            drawingCanvas.getChildren().remove(previewShape);
            previewShape = null;
        }
        if (Math.abs(x2 - x1) < 3 && Math.abs(y2 - y1) < 3) return; // noise

        Color  fill  = fillColorPicker.getValue();
        Color  stroke= strokeColorPicker.getValue();
        double thick = thicknessCombo.getValue();

        Shape shape = ShapeFactory.createShape(currentShapeType, x1, y1, x2, y2);
        ShapeFactory.applyDefault(shape, fill, stroke, thick);
        attachHandlers(shape);

        ShapeData data = new ShapeData(
                currentShapeType, x1, y1, x2, y2,
                ShapeFactory.toHex(fill),
                ShapeFactory.toHex(stroke),
                thick);

        history.execute(new AddShapeCommand(drawingCanvas, shape, shapeMap, data));
        selectionOverlay.toFront();
        markDirty();
        logger.log("SHAPE_ADD",
                String.format("%s (%.0f,%.0f)→(%.0f,%.0f)", currentShapeType, x1, y1, x2, y2));
        setStatus("Added " + currentShapeType);
    }

    /** Reshape a JavaFX Shape's internal geometry from drag coordinates. */
    private void reshapeNode(Shape s, double x1, double y1, double x2, double y2) {
        double minX = Math.min(x1, x2), minY = Math.min(y1, y2);
        double maxX = Math.max(x1, x2), maxY = Math.max(y1, y2);
        double w  = maxX - minX, h = maxY - minY;
        double cx = (minX + maxX) / 2.0, cy = (minY + maxY) / 2.0;

        if (s instanceof Rectangle r) {
            r.setX(minX); r.setY(minY);
            r.setWidth(Math.max(w, 1)); r.setHeight(Math.max(h, 1));
        } else if (s instanceof Circle c) {
            c.setCenterX(cx); c.setCenterY(cy);
            c.setRadius(Math.max(Math.min(w, h) / 2.0, 1));
        } else if (s instanceof Ellipse el) {
            el.setCenterX(cx); el.setCenterY(cy);
            el.setRadiusX(Math.max(w / 2.0, 1));
            el.setRadiusY(Math.max(h / 2.0, 1));
        } else if (s instanceof Line ln) {
            ln.setEndX(x2); ln.setEndY(y2);
        } else if (s instanceof Polygon pg) {
            pg.getPoints().setAll(cx, minY, minX, maxY, maxX, maxY);
        }
    }

    // =========================================================
    //  SELECT MODE
    // =========================================================

    private void handleSelectionPress(double x, double y) {
        dragLastX   = x; dragLastY = y;
        totalDeltaX = 0; totalDeltaY = 0;
        wasDragged  = false;

        Shape hit = pickShape(x, y);
        if (hit != null) selectShape(hit);
        else             clearSelection();
    }

    private void handleSelectionDrag(double x, double y) {
        if (selectedShape == null) return;
        double dx = x - dragLastX, dy = y - dragLastY;
        dragLastX = x; dragLastY = y;
        totalDeltaX += dx; totalDeltaY += dy;
        wasDragged = true;

        selectedShape.setTranslateX(selectedShape.getTranslateX() + dx);
        selectedShape.setTranslateY(selectedShape.getTranslateY() + dy);
        refreshOverlay();
    }

    private void handleSelectionRelease() {
        if (!wasDragged || selectedShape == null) return;
        ShapeData data = shapeMap.get(selectedShape);
        // Visual move already applied; record for undo
        final Shape  s  = selectedShape;
        final double dx = totalDeltaX, dy = totalDeltaY;
        history.execute(new Command() {
            @Override public void execute() { /* no-op: already moved */ }
            @Override public void undo() {
                s.setTranslateX(s.getTranslateX() - dx);
                s.setTranslateY(s.getTranslateY() - dy);
                if (data != null) {
                    data.setTranslateX(data.getTranslateX() - dx);
                    data.setTranslateY(data.getTranslateY() - dy);
                }
                refreshOverlay();
            }
            @Override public String describe() {
                return String.format("Move by (%.0f, %.0f)", dx, dy);
            }
        });
        if (data != null) {
            data.setTranslateX(data.getTranslateX() + dx);
            data.setTranslateY(data.getTranslateY() + dy);
        }
        markDirty();
        logger.log("SHAPE_MOVE", String.format("Δ(%.0f, %.0f)", dx, dy));
        setStatus("Moved shape");
    }

    /** Returns the topmost shape at canvas point (x, y), or null. */
    private Shape pickShape(double x, double y) {
        List<?> nodes = drawingCanvas.getChildren();
        for (int i = nodes.size() - 1; i >= 0; i--) {
            if (!(nodes.get(i) instanceof Shape s)) continue;
            if (s == selectionOverlay) continue;
            if (s.getBoundsInParent().contains(x, y)) return s;
        }
        return null;
    }

    private void selectShape(Shape shape) {
        selectedShape = shape;
        refreshOverlay();
        selectionOverlay.setVisible(true);
        drawingCanvas.setCursor(Cursor.MOVE);

        ShapeData data = shapeMap.get(shape);
        if (data != null) {
            safeSetColor(fillColorPicker,   data.getFillColor(),   Color.TRANSPARENT);
            safeSetColor(strokeColorPicker, data.getStrokeColor(), Color.BLACK);
            thicknessCombo.setValue(data.getThickness());
            setStatus("Selected: " + data.getType());
        }
        logger.log("SHAPE_SELECT_ITEM",
                data != null ? data.getType().name() : shape.getClass().getSimpleName());
    }

    private void clearSelection() {
        selectedShape = null;
        selectionOverlay.setVisible(false);
        drawingCanvas.setCursor(selectMode ? Cursor.DEFAULT : Cursor.CROSSHAIR);
        setStatus("Selection cleared");
    }

    private void refreshOverlay() {
        if (selectedShape == null) { selectionOverlay.setVisible(false); return; }
        Bounds b   = selectedShape.getBoundsInParent();
        double pad = 5;
        selectionOverlay.setX(b.getMinX() - pad);
        selectionOverlay.setY(b.getMinY() - pad);
        selectionOverlay.setWidth(b.getWidth()  + pad * 2);
        selectionOverlay.setHeight(b.getHeight() + pad * 2);
        selectionOverlay.toFront();
    }

    /** Attach per-shape click handler so selection also works by clicking directly. */
    private void attachHandlers(Shape shape) {
        shape.setOnMousePressed(e -> {
            if (selectMode && e.isPrimaryButtonDown()) {
                selectShape(shape);
                e.consume();
            }
        });
    }

    // =========================================================
    //  STYLE CONTROLS
    // =========================================================

    @FXML private void handleFillColorChange()   { applyStyleChange(); }
    @FXML private void handleStrokeColorChange() { applyStyleChange(); }
    @FXML private void handleThicknessChange()   { applyStyleChange(); }

    private void applyStyleChange() {
        if (selectedShape == null || !shapeMap.containsKey(selectedShape)) return;
        ShapeData data   = shapeMap.get(selectedShape);
        String newFill   = ShapeFactory.toHex(fillColorPicker.getValue());
        String newStroke = ShapeFactory.toHex(strokeColorPicker.getValue());
        double newThick  = thicknessCombo.getValue();

        history.execute(new StyleChangeCommand(selectedShape, data,
                newFill, newStroke, newThick));
        markDirty();
        logger.log("STYLE_CHANGE", data.getType().name());
        setStatus("Style updated");
    }

    // =========================================================
    //  TOOLBAR / MENU ACTIONS
    // =========================================================

    @FXML
    private void handleSelectMode() {
        selectMode = selectModeBtn.isSelected();
        drawingCanvas.setCursor(selectMode ? Cursor.DEFAULT : Cursor.CROSSHAIR);
        if (!selectMode) clearSelection();
        setStatus(selectMode ? "Selection mode" : "Draw mode: " + currentShapeType);
        logger.log("MODE_SWITCH", selectMode ? "SELECT" : "DRAW");
    }

    @FXML
    private void handleUndo() {
        String desc = history.undo();
        if (desc != null) {
            if (selectedShape != null
                    && !drawingCanvas.getChildren().contains(selectedShape)) {
                clearSelection();
            }
            refreshOverlay();
            markDirty();
            logger.log("UNDO", desc);
            setStatus("Undo: " + desc);
        } else {
            setStatus("Nothing to undo");
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedShape == null) { setStatus("No shape selected"); return; }
        ShapeData data = shapeMap.get(selectedShape);
        history.execute(new DeleteShapeCommand(drawingCanvas, selectedShape, shapeMap, data));
        logger.log("SHAPE_DELETE", data != null ? data.getType().name() : "?");
        setStatus("Deleted shape");
        clearSelection();
        markDirty();
    }

    @FXML
    private void handleNew() {
        drawingCanvas.getChildren().clear();
        drawingCanvas.getChildren().add(selectionOverlay);
        shapeMap.clear();
        history.clear();
        currentDrawing = null;
        isDirty = false;
        selectedShape = null;
        selectionOverlay.setVisible(false);
        logger.log("NEW", "Canvas cleared");
        setStatus("New drawing");
    }

    @FXML
    private void handleSave() {
        if (currentDrawing == null) { showSaveDialog(); return; }
        persistCurrentDrawing();
        logger.log("SAVE", "id=" + currentDrawing.getId());
        setStatus("Saved: " + currentDrawing.getName());
    }

    @FXML
    private void handleSaveAs() {
        showSaveDialog();
    }

    private void showSaveDialog() {
        TextInputDialog dlg = new TextInputDialog(
                currentDrawing != null ? currentDrawing.getName() : "My Drawing");
        dlg.setTitle("Save Drawing");
        dlg.setHeaderText("Enter a name for this drawing:");
        dlg.setContentText("Name:");
        dlg.showAndWait().ifPresent(name -> {
            if (name.isBlank()) return;
            if (currentDrawing == null) {
                currentDrawing = new DrawingData(name.trim());
                drawingDAO.insert(currentDrawing);
            } else {
                currentDrawing.setName(name.trim());
            }
            persistCurrentDrawing();
            logger.log("SAVE_AS", "name=" + name.trim());
            setStatus("Saved as: " + name.trim());
        });
    }

    private void persistCurrentDrawing() {
        if (currentDrawing == null) return;
        shapeDAO.deleteByDrawingId(currentDrawing.getId());
        for (ShapeData sd : shapeMap.values()) {
            sd.setDrawingId(currentDrawing.getId());
            shapeDAO.insert(sd);
        }
        currentDrawing.touch();
        drawingDAO.update(currentDrawing);
        isDirty = false;
    }

    @FXML
    private void handleOpen() {
        List<DrawingData> all = drawingDAO.findAll();
        if (all.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION,
                    "No saved drawings found.", ButtonType.OK).showAndWait();
            return;
        }
        ChoiceDialog<DrawingData> dlg = new ChoiceDialog<>(all.get(0), all);
        dlg.setTitle("Open Drawing");
        dlg.setHeaderText("Select a saved drawing:");
        dlg.setContentText("Drawing:");
        dlg.showAndWait().ifPresent(chosen -> {
            loadDrawing(chosen);
            logger.log("OPEN", "id=" + chosen.getId() + " name=" + chosen.getName());
            setStatus("Opened: " + chosen.getName());
        });
    }

    private void loadDrawing(DrawingData drawing) {
        handleNew();
        currentDrawing = drawing;
        for (ShapeData sd : shapeDAO.findByDrawingId(drawing.getId())) {
            Shape s = ShapeFactory.createFromData(sd);
            attachHandlers(s);
            drawingCanvas.getChildren().add(s);
            shapeMap.put(s, sd);
        }
        selectionOverlay.toFront();
        history.clear();
        isDirty = false;
    }

    @FXML
    private void handleClearAll() {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Clear all shapes from the canvas?",
                ButtonType.YES, ButtonType.NO);
        a.setTitle("Clear Canvas");
        a.showAndWait()
         .filter(b -> b == ButtonType.YES)
         .ifPresent(b -> handleNew());
    }

    @FXML
    private void handleLoggerChange() {
        LoggerStrategy s = switch (loggerCombo.getValue()) {
            case "File"     -> new FileLoggerStrategy();
            case "Database" -> new DatabaseLoggerStrategy();
            default         -> new ConsoleLoggerStrategy();
        };
        logger.setStrategy(s);
        logger.log("LOGGER_CHANGE", "Switched to: " + s.getName());
        setStatus("Logger: " + s.getName());
    }

    @FXML
    private void handleExit() {
        javafx.application.Platform.exit();
    }

    // =========================================================
    //  HELPERS
    // =========================================================

    private void markDirty() { isDirty = true; }

    private void setStatus(String msg) { statusLabel.setText(msg); }

    private void updateCoords(double x, double y) {
        coordsLabel.setText(String.format("x: %.0f  y: %.0f", x, y));
    }

    private void safeSetColor(ColorPicker cp, String hex, Color fallback) {
        try { cp.setValue(hex != null ? Color.web(hex) : fallback); }
        catch (Exception e) { cp.setValue(fallback); }
    }
}
