package fr.alessdevita.devlibfx.ui.ai;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

/**
 * Chat bubble with a small "typing" cursor animation.
 * You feed text via setText(). When typing=true, the cursor blinks.
 */
public class VoiceSynthesizerBubble extends HBox {

    private final Label text = new Label();
    private final Region cursor = new Region();
    private final Timeline blink;

    private boolean typing = false;

    public VoiceSynthesizerBubble() {
        setAlignment(Pos.TOP_LEFT);
        setSpacing(6);
        setPadding(new Insets(10, 12, 10, 12));
        setMaxWidth(520);

        setBackground(new Background(new BackgroundFill(
                Color.rgb(12, 28, 38, 0.78),
                new CornerRadii(8),
                Insets.EMPTY
        )));
        setStyle("-fx-border-color: rgba(120,235,255,0.55); -fx-border-radius: 8;");

        text.setWrapText(true);
        text.setTextFill(Color.rgb(200, 250, 255, 0.92));
        text.setFont(Font.font("Segoe UI", 13));
        HBox.setHgrow(text, Priority.ALWAYS);

        cursor.setMinSize(7, 16);
        cursor.setPrefSize(7, 16);
        cursor.setMaxSize(7, 16);
        cursor.setStyle("-fx-background-color: rgba(200,250,255,0.85);");
        cursor.setVisible(false);

        // ensure cursor stays aligned with text baseline-ish
        ChangeListener<Number> heightSync = (obs, o, n) -> cursor.setPrefHeight(Math.max(14, text.getFont().getSize() + 2));
        text.heightProperty().addListener(heightSync);

        getChildren().addAll(text, cursor);

        blink = new Timeline(new KeyFrame(Duration.millis(420), e -> {
            if (!typing) return;
            cursor.setVisible(!cursor.isVisible());
        }));
        blink.setCycleCount(Timeline.INDEFINITE);
        blink.play();
    }

    public void setText(String value) {
        text.setText(value == null ? "" : value);
    }

    public String getText() {
        return text.getText();
    }

    public void setTyping(boolean typing) {
        this.typing = typing;
        cursor.setVisible(typing);
    }

    public boolean isTyping() {
        return typing;
    }
}

