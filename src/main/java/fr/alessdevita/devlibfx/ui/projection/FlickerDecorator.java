package fr.alessdevita.devlibfx.ui.projection;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.util.Duration;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Adds a subtle flicker / electrical instability to any Node.
 */
public final class FlickerDecorator {
    private FlickerDecorator() {}

    /**
     * Installs flicker on the node and returns the running Timeline (so caller can stop it).
     */
    public static Timeline install(Node node) {
        return install(node, 0.035, 220);
    }

    public static Timeline install(Node node, double intensity, int tickMs) {
        Objects.requireNonNull(node, "node");
        double baseOpacity = node.getOpacity();
        double j = Math.max(0.0, intensity);
        int ms = Math.max(40, tickMs);

        Timeline t = new Timeline(new KeyFrame(Duration.millis(ms), e -> {
            ThreadLocalRandom r = ThreadLocalRandom.current();
            double spike = r.nextDouble() < 0.05 ? r.nextDouble(0.08, 0.18) : r.nextDouble(0.0, j);
            node.setOpacity(clamp01(baseOpacity - spike));
        }));
        t.setCycleCount(Timeline.INDEFINITE);
        t.play();
        node.sceneProperty().addListener((obs, o, n) -> {
            if (n == null) {
                t.stop();
                node.setOpacity(baseOpacity);
            }
        });
        return t;
    }

    private static double clamp01(double v) {
        if (v < 0) return 0;
        if (v > 1) return 1;
        return v;
    }
}

