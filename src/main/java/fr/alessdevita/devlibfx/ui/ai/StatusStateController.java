package fr.alessdevita.devlibfx.ui.ai;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Parent;
import javafx.scene.paint.Color;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Central controller that syncs a UI "state" and can apply a global tint/intensity to the root.
 * This is intentionally lightweight (no external CSS files).
 */
public class StatusStateController {

    public enum State {
        IDLE,
        ANALYZING,
        DEPLOYING
    }

    public static class Theme {
        private final Color accent;
        private final double scanlineAlpha;
        private final double glowIntensity;

        public Theme(Color accent, double scanlineAlpha, double glowIntensity) {
            this.accent = accent == null ? Color.rgb(110, 230, 255) : accent;
            this.scanlineAlpha = clamp01(scanlineAlpha);
            this.glowIntensity = clamp01(glowIntensity);
        }

        public Color getAccent() { return accent; }
        public double getScanlineAlpha() { return scanlineAlpha; }
        public double getGlowIntensity() { return glowIntensity; }
    }

    private final ObjectProperty<State> state = new SimpleObjectProperty<>(State.IDLE);
    private final Map<State, Theme> themes = new EnumMap<>(State.class);

    public StatusStateController() {
        themes.put(State.IDLE, new Theme(Color.rgb(110, 230, 255), 0.12, 0.45));
        themes.put(State.ANALYZING, new Theme(Color.rgb(255, 185, 80), 0.16, 0.70));
        themes.put(State.DEPLOYING, new Theme(Color.rgb(255, 95, 95), 0.18, 0.85));
    }

    public ObjectProperty<State> stateProperty() {
        return state;
    }

    public State getState() {
        return state.get();
    }

    public void setState(State state) {
        this.state.set(Objects.requireNonNull(state, "state"));
    }

    public Theme getTheme(State state) {
        return themes.getOrDefault(state, themes.get(State.IDLE));
    }

    /**
     * Applies a global style string on the root using the active theme accent.
     * This plays nicely with the rest of the library because it's just CSS variables-ish.
     */
    public void bindToRoot(Parent root) {
        Objects.requireNonNull(root, "root");
        apply(root, getTheme(getState()));
        state.addListener((obs, o, n) -> apply(root, getTheme(n)));
    }

    private void apply(Parent root, Theme theme) {
        Color a = theme.getAccent();
        String accent = String.format("rgba(%d,%d,%d,1.0)",
                (int) Math.round(a.getRed() * 255),
                (int) Math.round(a.getGreen() * 255),
                (int) Math.round(a.getBlue() * 255));

        // Keep it simple: expose an accent color and a "glow" intensity to be read by component styles if desired.
        root.setStyle(
                "-devlibfx-accent: " + accent + ";" +
                "-devlibfx-glow: " + theme.getGlowIntensity() + ";" +
                "-devlibfx-scanlines: " + theme.getScanlineAlpha() + ";"
        );
    }

    private static double clamp01(double v) {
        if (v < 0) return 0;
        if (v > 1) return 1;
        return v;
    }
}

