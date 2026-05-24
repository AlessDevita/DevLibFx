package fr.alessdevita.devlibfx.ui.debug;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Real-time heap usage monitor (simple line graph).
 */
public class MemoryHeapMonitor extends Region {

    private final Canvas canvas = new Canvas();
    private final AnimationTimer timer;

    private final Deque<Long> samples = new ArrayDeque<>();
    private int maxSamples = 240;
    private double sampleHz = 12.0;
    private double acc = 0.0;

    private long lastNanos = 0L;

    public MemoryHeapMonitor() {
        getChildren().add(canvas);
        setMinSize(180, 70);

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
                acc += dt;
                double step = 1.0 / Math.max(1e-6, sampleHz);
                if (acc >= step) {
                    acc -= step;
                    sampleOnce();
                }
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

    private void sampleOnce() {
        Runtime rt = Runtime.getRuntime();
        long used = rt.totalMemory() - rt.freeMemory();
        samples.addLast(used);
        while (samples.size() > maxSamples) samples.removeFirst();
    }

    private void redraw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) return;

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);

        // background frame
        g.setFill(Color.rgb(10, 20, 26, 0.65));
        g.fillRoundRect(0, 0, w, h, 8, 8);
        g.setStroke(Color.rgb(120, 235, 255, 0.35));
        g.strokeRoundRect(0.5, 0.5, w - 1, h - 1, 8, 8);

        if (samples.size() < 2) return;

        long max = 1;
        for (Long v : samples) max = Math.max(max, v);

        double pad = 8.0;
        double gw = Math.max(1, w - pad * 2);
        double gh = Math.max(1, h - pad * 2);

        g.setStroke(Color.rgb(110, 230, 255, 0.85));
        g.setLineWidth(1.5);

        int i = 0;
        double lastX = 0, lastY = 0;
        for (Long v : samples) {
            double x = pad + (i / (double) (maxSamples - 1)) * gw;
            double t = v / (double) max;
            double y = pad + (1.0 - t) * gh;
            if (i > 0) g.strokeLine(lastX, lastY, x, y);
            lastX = x;
            lastY = y;
            i++;
        }
    }

    public void setMaxSamples(int maxSamples) {
        this.maxSamples = Math.max(20, maxSamples);
        while (samples.size() > this.maxSamples) samples.removeFirst();
    }

    public void setSampleHz(double sampleHz) {
        this.sampleHz = Math.max(1.0, sampleHz);
    }
}

