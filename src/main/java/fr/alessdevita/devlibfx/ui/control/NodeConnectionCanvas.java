package fr.alessdevita.devlibfx.ui.control;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.BlendMode;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Canvas-based graph connector: draws luminous bezier curves between Nodes.
 */
public class NodeConnectionCanvas extends Region {

    public static class Connection {
        private final Node from;
        private final Node to;
        private Color color;
        private double width;

        public Connection(Node from, Node to) {
            this(from, to, Color.rgb(110, 230, 255, 0.75), 2.0);
        }

        public Connection(Node from, Node to, Color color, double width) {
            this.from = Objects.requireNonNull(from, "from");
            this.to = Objects.requireNonNull(to, "to");
            this.color = color == null ? Color.rgb(110, 230, 255, 0.75) : color;
            this.width = Math.max(0.5, width);
        }
    }

    private final Canvas canvas = new Canvas();
    private final List<Connection> connections = new ArrayList<>();
    private final AnimationTimer timer;

    public NodeConnectionCanvas() {
        getChildren().add(canvas);
        setMouseTransparent(true);

        ChangeListener<Number> relayout = (obs, o, n) -> layoutCanvas();
        widthProperty().addListener(relayout);
        heightProperty().addListener(relayout);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                redraw();
            }
        };
        timer.start();
    }

    private void layoutCanvas() {
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
        redraw();
    }

    public void clear() {
        connections.clear();
        redraw();
    }

    public void connect(Node from, Node to) {
        connections.add(new Connection(from, to));
    }

    public void connect(Connection c) {
        connections.add(Objects.requireNonNull(c, "c"));
    }

    private void redraw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) return;

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);
        if (getScene() == null) return;

        g.setGlobalBlendMode(BlendMode.SCREEN);
        for (Connection c : connections) {
            Bounds a = sceneToLocal(c.from.localToScene(c.from.getBoundsInLocal()));
            Bounds b = sceneToLocal(c.to.localToScene(c.to.getBoundsInLocal()));

            double x1 = (a.getMinX() + a.getMaxX()) * 0.5;
            double y1 = (a.getMinY() + a.getMaxY()) * 0.5;
            double x2 = (b.getMinX() + b.getMaxX()) * 0.5;
            double y2 = (b.getMinY() + b.getMaxY()) * 0.5;

            double dx = x2 - x1;
            double c1x = x1 + dx * 0.35;
            double c2x = x1 + dx * 0.65;
            double c1y = y1;
            double c2y = y2;

            // glow under-stroke
            g.setStroke(Color.color(c.color.getRed(), c.color.getGreen(), c.color.getBlue(), 0.22));
            g.setLineWidth(c.width + 6.0);
            g.beginPath();
            g.moveTo(x1, y1);
            g.bezierCurveTo(c1x, c1y, c2x, c2y, x2, y2);
            g.stroke();

            // main stroke
            g.setStroke(c.color);
            g.setLineWidth(c.width);
            g.beginPath();
            g.moveTo(x1, y1);
            g.bezierCurveTo(c1x, c1y, c2x, c2y, x2, y2);
            g.stroke();
        }
        g.setGlobalBlendMode(BlendMode.SRC_OVER);
    }
}

