package fr.alessdevita.devlibfx.ui.debug;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;

import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Single-line ticker showing current JVM threads and state.
 */
public class ThreadStatusTicker extends Region {

    private final Label label = new Label();
    private final Rectangle clip = new Rectangle();
    private final AnimationTimer timer;

    private double updateEverySeconds = 1.0;
    private double scrollSpeed = 60.0; // px/sec

    private double acc = 0.0;
    private long lastNanos = 0L;

    public ThreadStatusTicker() {
        setMinHeight(26);
        setPrefHeight(26);

        setBackground(new Background(new BackgroundFill(Color.rgb(10, 20, 26, 0.65), new CornerRadii(8), Insets.EMPTY)));
        setStyle("-fx-border-color: rgba(120,235,255,0.35); -fx-border-radius: 8;");

        label.setTextFill(Color.rgb(200, 250, 255, 0.9));
        label.setFont(Font.font("Consolas", 12));
        label.setPadding(new Insets(4, 10, 4, 10));
        getChildren().add(label);

        setClip(clip);

        ChangeListener<Number> relayout = (obs, o, n) -> layoutLabel();
        widthProperty().addListener(relayout);
        heightProperty().addListener(relayout);

        refreshText();

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0L) {
                    lastNanos = now;
                    return;
                }
                double dt = (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;
                acc += dt;
                if (acc >= updateEverySeconds) {
                    acc = 0.0;
                    refreshText();
                }
                tickScroll(dt);
            }
        };
        timer.start();
    }

    private void layoutLabel() {
        // clip via region bounds; label just moves horizontally
        label.relocate(label.getLayoutX(), 0);
    }

    private void refreshText() {
        Map<Thread, StackTraceElement[]> all = Thread.getAllStackTraces();
        String s = all.keySet().stream()
                .sorted(Comparator.comparing(Thread::getName))
                .limit(40)
                .map(t -> t.getName() + ":" + t.getState().name())
                .collect(Collectors.joining("   |   "));
        label.setText(s.isBlank() ? "No threads" : s);

        // reset to right side on refresh
        label.applyCss();
        label.layout();
        label.setLayoutX(getWidth());
    }

    private void tickScroll(double dt) {
        double x = label.getLayoutX();
        x -= scrollSpeed * dt;
        double textW = label.prefWidth(-1);
        if (x + textW < 0) x = getWidth();
        label.setLayoutX(x);
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        clip.setWidth(getWidth());
        clip.setHeight(getHeight());
        label.resizeRelocate(label.getLayoutX(), 0, label.prefWidth(-1), getHeight());
    }

    public void setUpdateEverySeconds(double updateEverySeconds) {
        this.updateEverySeconds = Math.max(0.2, updateEverySeconds);
    }

    public void setScrollSpeed(double scrollSpeed) {
        this.scrollSpeed = Math.max(10.0, scrollSpeed);
    }
}
