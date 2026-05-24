package fr.alessdevita.devlibfx.ui.debug;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

/**
 * Gauge-like heap usage indicator with alert animation when above critical threshold.
 */
public class HeapUsageIndicator extends Region {

    private final Canvas canvas = new Canvas();
    private final AnimationTimer timer;

    private long lastNanos = 0L;
    private double pulse = 0.0;

    private double warn = 0.70;
    private double crit = 0.85;

    public HeapUsageIndicator() {
        getChildren().add(canvas);
        setMinSize(160, 54);

        ChangeListener<Number> relayout = (obs, o, n) -> layoutCanvas();
        widthProperty().addListener(relayout);
        heightProperty().addListener(relayout);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0L) {
                    lastNanos = now;
                    redraw(0.0);
                    return;
                }
                double dt = (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;
                pulse = (pulse + dt) % 1.0;
                redraw(dt);
            }
        };
        timer.start();
    }

    private void layoutCanvas() {
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
    }

    private void redraw(double dt) {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) return;

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);

        Runtime rt = Runtime.getRuntime();
        long used = rt.totalMemory() - rt.freeMemory();
        long max = Math.max(1L, rt.maxMemory());
        double u = used / (double) max;

        g.setFill(Color.rgb(10, 20, 26, 0.65));
        g.fillRoundRect(0, 0, w, h, 8, 8);
        g.setStroke(Color.rgb(120, 235, 255, 0.35));
        g.strokeRoundRect(0.5, 0.5, w - 1, h - 1, 8, 8);

        double pad = 10;
        double bw = w - pad * 2;
        double bh = 12;
        double x = pad;
        double y = h * 0.5 - bh * 0.5;

        Color c = Color.rgb(110, 230, 255, 0.85);
        if (u >= crit) c = Color.rgb(255, 95, 95, 0.95);
        else if (u >= warn) c = Color.rgb(255, 185, 80, 0.92);

        // background bar
        g.setFill(Color.rgb(0, 0, 0, 0.25));
        g.fillRoundRect(x, y, bw, bh, 6, 6);

        double fillW = bw * clamp01(u);
        double a = 1.0;
        if (u >= crit) {
            // pulse alpha
            a = 0.6 + 0.4 * Math.sin(pulse * Math.PI * 2);
        }
        g.setFill(Color.color(c.getRed(), c.getGreen(), c.getBlue(), a));
        g.fillRoundRect(x, y, fillW, bh, 6, 6);
    }

    public void setThresholds(double warn01, double crit01) {
        this.warn = clamp01(warn01);
        this.crit = clamp01(Math.max(this.warn, crit01));
    }

    private static double clamp01(double v) {
        if (v < 0) return 0;
        if (v > 1) return 1;
        return v;
    }
}

