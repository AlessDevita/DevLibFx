package fr.alessdevita.devlibfx.ui.ai;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Audio activity visualizer. This class does not capture audio;
 * feed it with levels via setInputLevel/setOutputLevel.
 */
public class VoiceIndicator extends Region {

    private final Canvas canvas = new Canvas();
    private final AnimationTimer timer;

    private volatile double inLevel = 0.0;  // 0..1
    private volatile double outLevel = 0.0; // 0..1

    private long lastNanos = 0L;

    public VoiceIndicator() {
        getChildren().add(canvas);
        setMinSize(160, 44);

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

        g.setFill(Color.rgb(10, 20, 26, 0.65));
        g.fillRoundRect(0, 0, w, h, 8, 8);
        g.setStroke(Color.rgb(120, 235, 255, 0.35));
        g.strokeRoundRect(0.5, 0.5, w - 1, h - 1, 8, 8);

        double mid = h * 0.5;
        double pad = 10;

        // pseudo-waveform from levels + jitter
        ThreadLocalRandom r = ThreadLocalRandom.current();
        int bars = 36;
        double bw = (w - pad * 2) / bars;

        for (int i = 0; i < bars; i++) {
            double x = pad + i * bw;
            double t = i / (double) (bars - 1);
            double shape = 0.35 + 0.65 * Math.sin(t * Math.PI);
            double ampIn = clamp01(inLevel) * shape * (0.75 + r.nextDouble(0.25));
            double ampOut = clamp01(outLevel) * shape * (0.75 + r.nextDouble(0.25));

            double inH = ampIn * (h * 0.42);
            double outH = ampOut * (h * 0.42);

            g.setFill(Color.rgb(110, 230, 255, 0.75));
            g.fillRect(x, mid - inH, Math.max(1, bw - 1), inH);

            g.setFill(Color.rgb(160, 245, 200, 0.70));
            g.fillRect(x, mid, Math.max(1, bw - 1), outH);
        }
    }

    public void setInputLevel(double level01) {
        this.inLevel = clamp01(level01);
    }

    public void setOutputLevel(double level01) {
        this.outLevel = clamp01(level01);
    }

    private static double clamp01(double v) {
        if (v < 0) return 0;
        if (v > 1) return 1;
        return v;
    }
}

