package fr.alessdevita.devlibfx.ui.ai;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

/**
 * Small glowing status indicator: ONLINE / ANALYZING / IDLE.
 */
public class StatusBadge extends Label {

    private final DropShadow glow = new DropShadow();
    private Timeline pulse;

    public StatusBadge(String text) {
        super(text);
        setPadding(new Insets(4, 9, 4, 9));
        setFont(Font.font("Segoe UI Semibold", 11));
        setTextFill(Color.rgb(210, 250, 255, 0.92));
        setBackground(new Background(new BackgroundFill(Color.rgb(12, 26, 34, 0.72), new CornerRadii(6), Insets.EMPTY)));
        setStyle("-fx-border-color: rgba(120,235,255,0.55); -fx-border-radius: 6;");

        glow.setRadius(10);
        glow.setSpread(0.18);
        glow.setColor(Color.rgb(110, 230, 255, 0.55));
        setEffect(glow);

        startPulse();
    }

    public void setGlowColor(Color c) {
        if (c != null) glow.setColor(c);
    }

    public void startPulse() {
        if (pulse != null) pulse.stop();
        pulse = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(glow.radiusProperty(), 8.0),
                        new KeyValue(glow.spreadProperty(), 0.10)
                ),
                new KeyFrame(Duration.seconds(1.2),
                        new KeyValue(glow.radiusProperty(), 14.0),
                        new KeyValue(glow.spreadProperty(), 0.22)
                )
        );
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Timeline.INDEFINITE);
        pulse.play();
    }

    public void stopPulse() {
        if (pulse != null) pulse.stop();
    }
}

