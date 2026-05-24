package fr.alessdevita.devlibfx.sbc.ui.safety;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

import java.util.Objects;

/**
 * Visual safety layer for critical actions:
 * - shows a confirmation pane with a countdown
 * - only executes action after countdown is complete and user clicks "Authorize"
 */
public class CriticalActionGuard extends StackPane {

    private final VBox card = new VBox(10);
    private final Label title = new Label("CRITICAL ACTION");
    private final Label details = new Label();
    private final Button authorize = new Button("Authorize");
    private final Button cancel = new Button("Cancel");
    private final Label countdown = new Label();

    private Timeline timer;
    private int remainingSeconds = 0;

    public CriticalActionGuard() {
        setVisible(false);
        setManaged(false);
        setPickOnBounds(true);
        setStyle("-fx-background-color: rgba(0,0,0,0.45);");

        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(12));
        card.setMaxWidth(520);
        card.setStyle("-fx-background-color: rgba(10,20,26,0.85); -fx-border-color: rgba(255,185,80,0.55); " +
                "-fx-border-radius: 10; -fx-background-radius: 10;");

        title.setTextFill(Color.rgb(255, 185, 80, 0.95));
        title.setFont(Font.font("Segoe UI Semibold", 14));

        details.setWrapText(true);
        details.setTextFill(Color.rgb(200, 250, 255, 0.92));
        details.setFont(Font.font("Segoe UI", 12));

        countdown.setTextFill(Color.rgb(200, 250, 255, 0.8));
        countdown.setFont(Font.font("Consolas", 12));

        authorize.setDisable(true);
        authorize.setStyle(buttonStyle("rgba(255,185,80,0.18)", "rgba(255,185,80,0.75)"));
        cancel.setStyle(buttonStyle("rgba(12,26,34,0.75)", "rgba(120,235,255,0.35)"));

        HBox actions = new HBox(10, authorize, cancel);
        actions.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(title, details, countdown, actions);
        getChildren().add(card);
        StackPane.setAlignment(card, Pos.CENTER);

        cancel.setOnAction(e -> hide());
    }

    public void confirm(String description, int seconds, Runnable action) {
        Objects.requireNonNull(action, "action");
        details.setText(description == null ? "" : description);
        remainingSeconds = Math.max(1, seconds);
        authorize.setDisable(true);
        countdown.setText("Authorize in " + remainingSeconds + "s");

        if (timer != null) timer.stop();
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            remainingSeconds--;
            if (remainingSeconds <= 0) {
                countdown.setText("Ready");
                authorize.setDisable(false);
                timer.stop();
            } else {
                countdown.setText("Authorize in " + remainingSeconds + "s");
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();

        authorize.setOnAction(e -> {
            hide();
            action.run();
        });

        setVisible(true);
        toFront();
    }

    public void hide() {
        if (timer != null) timer.stop();
        setVisible(false);
    }

    private static String buttonStyle(String bg, String border) {
        return "-fx-background-color: " + bg + "; -fx-text-fill: rgba(200,250,255,0.92); " +
                "-fx-border-color: " + border + "; -fx-border-radius: 6; -fx-background-radius: 6;";
    }
}

