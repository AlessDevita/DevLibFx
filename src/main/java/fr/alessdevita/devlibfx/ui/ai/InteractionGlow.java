package fr.alessdevita.devlibfx.ui.ai;

import javafx.scene.Node;
import javafx.scene.effect.Bloom;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.paint.Color;

import java.util.Objects;

/**
 * Utility to apply a hover-only glow to any Node.
 */
public final class InteractionGlow {
    private InteractionGlow() {}

    public static void install(Node node) {
        install(node, Color.rgb(110, 230, 255, 0.65), 14.0);
    }

    public static void install(Node node, Color glowColor, double radius) {
        Objects.requireNonNull(node, "node");
        Color c = glowColor == null ? Color.rgb(110, 230, 255, 0.65) : glowColor;
        double r = Math.max(0.0, radius);

        Effect original = node.getEffect();

        DropShadow ds = new DropShadow();
        ds.setRadius(r);
        ds.setSpread(0.12);
        ds.setColor(c);
        Bloom bloom = new Bloom(0.15);
        ds.setInput(bloom);

        node.hoverProperty().addListener((obs, was, is) -> {
            if (is) node.setEffect(ds);
            else node.setEffect(original);
        });
    }
}

