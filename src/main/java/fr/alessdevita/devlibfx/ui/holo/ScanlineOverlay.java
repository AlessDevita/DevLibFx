package fr.alessdevita.devlibfx.ui.holo;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

/**
 * Full-surface scanline overlay (CRT / holographic projection vibe).
 * Add it as the last child in a StackPane so it sits on top.
 */
public class ScanlineOverlay extends Region {

    private final Canvas canvas = new Canvas();
    private final AnimationTimer timer;

    private double lineSpacing = 3.0;
    private double lineThickness = 1.0;
    private double alpha = 0.14;
    private double driftSpeed = 18.0; // px/sec

    private long lastNanos = 0L;
    private double offsetY = 0.0;

    public ScanlineOverlay() {
        getChildren().add(canvas);
        setMouseTransparent(true);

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
                offsetY = (offsetY + driftSpeed * dt) % Math.max(1.0, lineSpacing);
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

    private void redraw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) return;

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);

        g.setFill(Color.rgb(0, 0, 0, alpha));
        for (double y = -lineSpacing; y < h + lineSpacing; y += lineSpacing) {
            double yy = y + offsetY;
            g.fillRect(0, yy, w, lineThickness);
        }
    }

    public void setLineSpacing(double lineSpacing) {
        this.lineSpacing = Math.max(1.0, lineSpacing);
        redraw();
    }

    public void setLineThickness(double lineThickness) {
        this.lineThickness = Math.max(0.5, lineThickness);
        redraw();
    }

    public void setAlpha(double alpha) {
        this.alpha = Math.max(0.0, Math.min(1.0, alpha));
        redraw();
    }

    public void setDriftSpeed(double driftSpeed) {
        this.driftSpeed = driftSpeed;
    }
}

