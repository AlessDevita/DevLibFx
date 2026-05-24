package fr.alessdevita.devlibfx.game.loop;

import javafx.animation.AnimationTimer;

import java.util.Objects;

/**
 * A small JavaFX-friendly fixed timestep loop:
 * - update(dtSeconds) is called at a fixed rate
 * - render(alpha) is called every frame
 */
public class FixedTimestepLoop extends AnimationTimer implements GameLoop {

    public interface UpdateCallback {
        void update(double dtSeconds);
    }

    public interface RenderCallback {
        void render(double alpha);
    }

    private final double fixedDtSeconds;
    private final UpdateCallback onUpdate;
    private final RenderCallback onRender;

    private boolean running;
    private long lastNanos;
    private double accumulatorSeconds;

    public FixedTimestepLoop(double fixedDtSeconds, UpdateCallback onUpdate, RenderCallback onRender) {
        if (fixedDtSeconds <= 0) throw new IllegalArgumentException("fixedDtSeconds must be > 0");
        this.fixedDtSeconds = fixedDtSeconds;
        this.onUpdate = Objects.requireNonNull(onUpdate, "onUpdate");
        this.onRender = Objects.requireNonNull(onRender, "onRender");
    }

    @Override
    public void start() {
        running = true;
        lastNanos = 0L;
        accumulatorSeconds = 0.0;
        super.start();
    }

    @Override
    public void stop() {
        running = false;
        super.stop();
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public void handle(long now) {
        if (!running) return;
        if (lastNanos == 0L) {
            lastNanos = now;
            return;
        }

        double frameSeconds = (now - lastNanos) / 1_000_000_000.0;
        lastNanos = now;

        // Avoid spiral of death on long stalls (debugger, window drag, etc.)
        if (frameSeconds > 0.25) frameSeconds = 0.25;

        accumulatorSeconds += frameSeconds;
        while (accumulatorSeconds >= fixedDtSeconds) {
            onUpdate.update(fixedDtSeconds);
            accumulatorSeconds -= fixedDtSeconds;
        }

        double alpha = accumulatorSeconds / fixedDtSeconds;
        onRender.render(alpha);
    }
}

