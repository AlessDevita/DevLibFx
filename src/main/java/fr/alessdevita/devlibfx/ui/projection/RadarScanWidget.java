package fr.alessdevita.devlibfx.ui.projection;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.BlendMode;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * Circular radar scan with rotating sweep. You can register "targets" (Nodes)
 * and it will draw pings at their relative position (if inside range).
 */
public class RadarScanWidget extends Region {

    private final Canvas canvas = new Canvas();
    private final AnimationTimer timer;

    private final List<Node> targets = new ArrayList<>();

    private long lastNanos = 0L;
    private double angle = 0.0;

    private double sweepSpeedRad = Math.PI * 0.8; // rad/sec
    private Color color = Color.rgb(110, 230, 255);
    private double alpha = 0.85;

    public RadarScanWidget() {
        getChildren().add(canvas);
        setMinSize(120, 120);

        ChangeListener<Number> relayout = (obs, o, n) -> layoutCanvas();
        widthProperty().addListener(relayout);
        heightProperty().addListener(relayout);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0L) {
                    lastNanos = now;
                    redraw();
                    return;
                }
                double dt = (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;
                angle = (angle + sweepSpeedRad * dt) % (Math.PI * 2);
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

    public void addTarget(Node node) {
        if (node != null) targets.add(node);
    }

    public void clearTargets() {
        targets.clear();
    }

    private void redraw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) return;

        double size = Math.min(w, h);
        double cx = w * 0.5;
        double cy = h * 0.5;
        double r = size * 0.48;

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);

        // background
        g.setFill(Color.rgb(8, 16, 20, 0.70));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
        g.setStroke(Color.rgb(120, 235, 255, 0.35));
        g.setLineWidth(1.2);
        g.strokeOval(cx - r, cy - r, r * 2, r * 2);

        // rings
        g.setLineWidth(1.0);
        for (int i = 1; i <= 3; i++) {
            double rr = r * (i / 3.0);
            g.strokeOval(cx - rr, cy - rr, rr * 2, rr * 2);
        }
        g.strokeLine(cx - r, cy, cx + r, cy);
        g.strokeLine(cx, cy - r, cx, cy + r);

        // sweep
        g.setGlobalBlendMode(BlendMode.SCREEN);
        for (int i = 0; i < 28; i++) {
            double t = i / 27.0;
            double a = angle - t * 0.9;
            double aa = alpha * (1.0 - t) * 0.35;
            g.setStroke(Color.color(color.getRed(), color.getGreen(), color.getBlue(), aa));
            g.setLineWidth(2.0);
            double x = cx + Math.cos(a) * r;
            double y = cy + Math.sin(a) * r;
            g.strokeLine(cx, cy, x, y);
        }

        // target pings (relative to this widget in scene coords)
        if (getScene() != null) {
            Bounds my = localToScene(getLayoutBounds());
            Point2D myCenter = new Point2D((my.getMinX() + my.getMaxX()) * 0.5, (my.getMinY() + my.getMaxY()) * 0.5);
            for (Node t : targets) {
                if (t == null) continue;
                Bounds b = t.localToScene(t.getBoundsInLocal());
                Point2D p = new Point2D((b.getMinX() + b.getMaxX()) * 0.5, (b.getMinY() + b.getMaxY()) * 0.5);
                Point2D d = p.subtract(myCenter);

                // map scene delta to radar radius, clamp
                double maxScene = 500.0;
                double px = clamp(-1, 1, d.getX() / maxScene);
                double py = clamp(-1, 1, d.getY() / maxScene);
                double rr = Math.hypot(px, py);
                if (rr > 1.0) continue;

                double tx = cx + px * r;
                double ty = cy + py * r;
                g.setFill(Color.color(color.getRed(), color.getGreen(), color.getBlue(), 0.65));
                g.fillOval(tx - 2.2, ty - 2.2, 4.4, 4.4);
            }
        }

        g.setGlobalBlendMode(BlendMode.SRC_OVER);
    }

    public void setSweepSpeedRad(double sweepSpeedRad) {
        this.sweepSpeedRad = sweepSpeedRad;
    }

    public void setColor(Color color) {
        if (color != null) this.color = color;
    }

    private static double clamp(double min, double max, double v) {
        return Math.max(min, Math.min(max, v));
    }
}

