package fr.alessdevita.devlibfx.ui.control;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Real-time data stream monitor with in/out series and alert coloring.
 * Feed it via addIn(bytes) / addOut(bytes).
 */
public class DataStreamMonitor extends Region {

    private final Canvas canvas = new Canvas();
    private final AnimationTimer timer;

    private final Deque<Double> inSeries = new ArrayDeque<>();
    private final Deque<Double> outSeries = new ArrayDeque<>();

    private int maxSamples = 240;
    private long lastNanos = 0L;

    // decays to zero if not fed
    private double inValue = 0.0;
    private double outValue = 0.0;

    // thresholds in "units per sec" (caller decides what unit means)
    private double warn = 180.0;
    private double crit = 320.0;

    public DataStreamMonitor() {
        getChildren().add(canvas);
        setMinSize(200, 90);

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

                // decay values slowly
                inValue = Math.max(0.0, inValue - dt * warn * 0.35);
                outValue = Math.max(0.0, outValue - dt * warn * 0.35);

                sample(inValue, outValue);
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

    public void addIn(double value) {
        inValue += Math.max(0.0, value);
    }

    public void addOut(double value) {
        outValue += Math.max(0.0, value);
    }

    private void sample(double inV, double outV) {
        inSeries.addLast(inV);
        outSeries.addLast(outV);
        while (inSeries.size() > maxSamples) inSeries.removeFirst();
        while (outSeries.size() > maxSamples) outSeries.removeFirst();
    }

    private void redraw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) return;

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);

        g.setFill(Color.rgb(10, 20, 26, 0.65));
        g.fillRoundRect(0, 0, w, h, 8, 8);
        g.setStroke(Color.rgb(120, 235, 255, 0.35));
        g.strokeRoundRect(0.5, 0.5, w - 1, h - 1, 8, 8);

        if (inSeries.size() < 2) return;

        double max = 1.0;
        for (Double v : inSeries) max = Math.max(max, v);
        for (Double v : outSeries) max = Math.max(max, v);

        double pad = 10.0;
        double gw = Math.max(1.0, w - pad * 2);
        double gh = Math.max(1.0, h - pad * 2);

        // color alert based on combined magnitude
        double combined = inValue + outValue;
        Color inC = Color.rgb(110, 230, 255, 0.85);
        Color outC = Color.rgb(160, 245, 200, 0.80);
        if (combined >= crit) {
            inC = Color.rgb(255, 95, 95, 0.90);
            outC = Color.rgb(255, 95, 95, 0.70);
        } else if (combined >= warn) {
            inC = Color.rgb(255, 185, 80, 0.90);
            outC = Color.rgb(255, 185, 80, 0.70);
        }

        drawSeries(g, inSeries, inC, pad, gw, gh, max);
        drawSeries(g, outSeries, outC, pad, gw, gh, max);
    }

    private void drawSeries(GraphicsContext g, Deque<Double> series, Color c, double pad, double gw, double gh, double max) {
        g.setStroke(c);
        g.setLineWidth(1.6);
        int i = 0;
        double lastX = 0, lastY = 0;
        for (Double v : series) {
            double x = pad + (i / (double) (maxSamples - 1)) * gw;
            double t = v / max;
            double y = pad + (1.0 - t) * gh;
            if (i > 0) g.strokeLine(lastX, lastY, x, y);
            lastX = x;
            lastY = y;
            i++;
        }
    }

    public void setThresholds(double warn, double crit) {
        this.warn = Math.max(0.0, warn);
        this.crit = Math.max(this.warn, crit);
    }
}

