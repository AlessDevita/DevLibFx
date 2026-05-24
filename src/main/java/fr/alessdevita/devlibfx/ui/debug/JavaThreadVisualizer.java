package fr.alessdevita.devlibfx.ui.debug;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import java.util.EnumMap;
import java.util.Map;

/**
 * Visualizes JVM threads by state (counts per state) as a small bar chart.
 */
public class JavaThreadVisualizer extends Region {

    private final Canvas canvas = new Canvas();
    private final AnimationTimer timer;

    private long lastNanos = 0L;
    private double updateEverySeconds = 1.0;
    private double acc = 0.0;

    private Map<Thread.State, Integer> counts = new EnumMap<>(Thread.State.class);

    public JavaThreadVisualizer() {
        getChildren().add(canvas);
        setMinSize(220, 90);

        ChangeListener<Number> relayout = (obs, o, n) -> layoutCanvas();
        widthProperty().addListener(relayout);
        heightProperty().addListener(relayout);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0L) {
                    lastNanos = now;
                    sample();
                    redraw();
                    return;
                }
                double dt = (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;
                acc += dt;
                if (acc >= updateEverySeconds) {
                    acc = 0.0;
                    sample();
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

    private void sample() {
        EnumMap<Thread.State, Integer> m = new EnumMap<>(Thread.State.class);
        for (Thread t : Thread.getAllStackTraces().keySet()) {
            m.merge(t.getState(), 1, Integer::sum);
        }
        counts = m;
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

        Thread.State[] states = new Thread.State[]{
                Thread.State.RUNNABLE,
                Thread.State.WAITING,
                Thread.State.TIMED_WAITING,
                Thread.State.BLOCKED,
                Thread.State.NEW,
                Thread.State.TERMINATED
        };

        int max = 1;
        for (Thread.State s : states) max = Math.max(max, counts.getOrDefault(s, 0));

        double pad = 10;
        double gw = Math.max(1, w - pad * 2);
        double gh = Math.max(1, h - pad * 2);
        double bw = gw / states.length;

        for (int i = 0; i < states.length; i++) {
            Thread.State s = states[i];
            int v = counts.getOrDefault(s, 0);
            double t = v / (double) max;
            double barH = t * gh;
            double x = pad + i * bw + 4;
            double y = pad + (gh - barH);

            Color c = switch (s) {
                case RUNNABLE -> Color.rgb(160, 245, 200, 0.85);
                case WAITING, TIMED_WAITING -> Color.rgb(110, 230, 255, 0.75);
                case BLOCKED -> Color.rgb(255, 185, 80, 0.85);
                case TERMINATED -> Color.rgb(255, 95, 95, 0.75);
                default -> Color.rgb(200, 250, 255, 0.55);
            };
            g.setFill(c);
            g.fillRoundRect(x, y, Math.max(2, bw - 8), barH, 6, 6);
        }
    }

    public void setUpdateEverySeconds(double updateEverySeconds) {
        this.updateEverySeconds = Math.max(0.2, updateEverySeconds);
    }
}

