package fr.alessdevita.devlibfx.ui.system;

import javafx.beans.value.ChangeListener;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import java.util.Objects;

/**
 * Flexible connector that draws a line between two Nodes.
 * Put it in the same parent as the connected nodes (ideally a Pane).
 */
public class ConnectionNode extends Region {

    private final Canvas canvas = new Canvas();
    private Node from;
    private Node to;

    private Color color = Color.rgb(90, 210, 255, 0.65);
    private double width = 2.0;
    private boolean curved = true;

    public ConnectionNode() {
        getChildren().add(canvas);
        setMouseTransparent(true);

        ChangeListener<Number> relayout = (obs, o, n) -> layoutCanvas();
        this.widthProperty().addListener(relayout);
        this.heightProperty().addListener(relayout);
    }

    private void layoutCanvas() {
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
        redraw();
    }

    public void bind(Node from, Node to) {
        this.from = Objects.requireNonNull(from, "from");
        this.to = Objects.requireNonNull(to, "to");
        redraw();

        ChangeListener<Object> l = (obs, o, n) -> redraw();
        from.layoutBoundsProperty().addListener(l);
        to.layoutBoundsProperty().addListener(l);
        from.localToSceneTransformProperty().addListener(l);
        to.localToSceneTransformProperty().addListener(l);
    }

    private void redraw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) return;

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);
        if (from == null || to == null || getScene() == null) return;

        Bounds bFrom = sceneToLocal(from.localToScene(from.getBoundsInLocal()));
        Bounds bTo = sceneToLocal(to.localToScene(to.getBoundsInLocal()));

        double x1 = (bFrom.getMinX() + bFrom.getMaxX()) * 0.5;
        double y1 = (bFrom.getMinY() + bFrom.getMaxY()) * 0.5;
        double x2 = (bTo.getMinX() + bTo.getMaxX()) * 0.5;
        double y2 = (bTo.getMinY() + bTo.getMaxY()) * 0.5;

        g.setStroke(color);
        g.setLineWidth(width);

        if (!curved) {
            g.strokeLine(x1, y1, x2, y2);
            return;
        }

        double dx = x2 - x1;
        double c1x = x1 + dx * 0.35;
        double c2x = x1 + dx * 0.65;
        double c1y = y1;
        double c2y = y2;
        g.beginPath();
        g.moveTo(x1, y1);
        g.bezierCurveTo(c1x, c1y, c2x, c2y, x2, y2);
        g.stroke();
    }

    public void setColor(Color color) {
        if (color != null) this.color = color;
        redraw();
    }

    public void setStrokeWidth(double width) {
        this.width = Math.max(0.5, width);
        redraw();
    }

    public void setCurved(boolean curved) {
        this.curved = curved;
        redraw();
    }
}

