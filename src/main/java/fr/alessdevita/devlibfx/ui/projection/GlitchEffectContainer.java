package fr.alessdevita.devlibfx.ui.projection;

import javafx.animation.AnimationTimer;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DisplacementMap;
import javafx.scene.effect.Effect;
import javafx.scene.effect.FloatMap;
import javafx.scene.layout.StackPane;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Container that occasionally applies "glitch" distortions (pixel displacement + minor color shift).
 * Intended for holographic / unstable data projection vibe.
 */
public class GlitchEffectContainer extends StackPane {

    private final DisplacementMap displacement = new DisplacementMap();
    private final FloatMap floatMap = new FloatMap();
    private final ColorAdjust colorAdjust = new ColorAdjust();
    private final AnimationTimer timer;

    private boolean enabled = true;
    private double intensity = 0.22;
    private double glitchChancePerSecond = 0.55;

    private long lastNanos = 0L;
    private double acc = 0.0;

    public GlitchEffectContainer() {
        displacement.setMapData(floatMap);
        displacement.setScaleX(0.0);
        displacement.setScaleY(0.0);

        colorAdjust.setHue(0.0);
        colorAdjust.setSaturation(0.0);
        colorAdjust.setInput(displacement);
        setEffect(colorAdjust);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!enabled) return;
                if (lastNanos == 0L) {
                    lastNanos = now;
                    return;
                }
                double dt = (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;
                tick(dt);
            }
        };
        timer.start();
    }

    private void tick(double dt) {
        acc += dt;
        if (acc < 0.06) return;
        acc = 0.0;

        ThreadLocalRandom r = ThreadLocalRandom.current();
        boolean doGlitch = r.nextDouble() < glitchChancePerSecond * 0.06;
        if (!doGlitch) {
            // relax quickly back to normal
            displacement.setScaleX(lerp(displacement.getScaleX(), 0.0, 0.25));
            displacement.setScaleY(lerp(displacement.getScaleY(), 0.0, 0.25));
            colorAdjust.setHue(lerp(colorAdjust.getHue(), 0.0, 0.25));
            colorAdjust.setSaturation(lerp(colorAdjust.getSaturation(), 0.0, 0.25));
            setTranslateX(lerp(getTranslateX(), 0.0, 0.30));
            return;
        }

        rebuildFloatMap();
        double s = clamp(0.0, 1.0, intensity);
        displacement.setScaleX(r.nextDouble(8, 24) * s);
        displacement.setScaleY(r.nextDouble(2, 12) * s);
        colorAdjust.setHue(r.nextDouble(-0.06, 0.06) * s);
        colorAdjust.setSaturation(r.nextDouble(0.0, 0.25) * s);
        setTranslateX(r.nextDouble(-2.0, 2.0) * s);
    }

    private void rebuildFloatMap() {
        // Very small map (fast). It still creates a visible distortion.
        int w = 64;
        int h = 64;
        if (floatMap.getWidth() != w || floatMap.getHeight() != h) {
            floatMap.setWidth(w);
            floatMap.setHeight(h);
        }
        ThreadLocalRandom r = ThreadLocalRandom.current();
        for (int y = 0; y < h; y++) {
            // horizontal bands look "digital"
            float base = (float) (r.nextDouble(-0.25, 0.25));
            for (int x = 0; x < w; x++) {
                float dx = (float) (base + r.nextDouble(-0.05, 0.05));
                float dy = (float) (r.nextDouble(-0.05, 0.05));
                floatMap.setSamples(x, y, dx, dy);
            }
        }
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            displacement.setScaleX(0.0);
            displacement.setScaleY(0.0);
            colorAdjust.setHue(0.0);
            colorAdjust.setSaturation(0.0);
            setTranslateX(0.0);
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setIntensity(double intensity) {
        this.intensity = intensity;
    }

    public void setGlitchChancePerSecond(double glitchChancePerSecond) {
        this.glitchChancePerSecond = Math.max(0.0, glitchChancePerSecond);
    }

    /**
     * Allows you to chain other effects above/below the glitch.
     */
    public void setChildEffect(Effect effect) {
        if (effect == null) {
            setEffect(colorAdjust);
        } else {
            colorAdjust.setInput(effect);
            setEffect(colorAdjust);
        }
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double clamp(double min, double max, double v) {
        return Math.max(min, Math.min(max, v));
    }
}

