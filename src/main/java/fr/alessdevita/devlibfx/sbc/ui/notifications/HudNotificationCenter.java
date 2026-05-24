package fr.alessdevita.devlibfx.sbc.ui.notifications;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

/**
 * HUD notification overlay (in-app). OS-native notifications require platform-specific integration;
 * this component is the display surface for those events.
 */
public class HudNotificationCenter extends StackPane {

    private final VBox stack = new VBox(8);

    public HudNotificationCenter() {
        setMouseTransparent(true);
        setPickOnBounds(false);
        setManaged(false);
        setPadding(new Insets(12));
        getChildren().add(stack);
        StackPane.setAlignment(stack, Pos.TOP_RIGHT);
    }

    public void push(HudNotification n) {
        if (n == null) return;
        Platform.runLater(() -> {
            StackPane card = new StackPane();
            card.setPadding(new Insets(10, 12, 10, 12));
            card.setBackground(new Background(new BackgroundFill(Color.rgb(10, 20, 26, 0.78), new CornerRadii(8), Insets.EMPTY)));
            card.setStyle("-fx-border-color: rgba(120,235,255,0.25); -fx-border-radius: 8;");

            Label t = new Label(n.getTitle());
            t.setTextFill(n.getColor());
            t.setFont(Font.font("Segoe UI Semibold", 12));

            Label m = new Label(n.getMessage());
            m.setWrapText(true);
            m.setTextFill(Color.rgb(200, 250, 255, 0.92));
            m.setFont(Font.font("Segoe UI", 12));

            VBox box = new VBox(4, t, m);
            card.getChildren().add(box);

            stack.getChildren().add(0, card);
            if (stack.getChildren().size() > 5) stack.getChildren().remove(stack.getChildren().size() - 1);

            FadeTransition ft = new FadeTransition(Duration.seconds(4), card);
            ft.setFromValue(1.0);
            ft.setToValue(0.0);
            ft.setDelay(Duration.seconds(2));
            ft.setOnFinished(e -> stack.getChildren().remove(card));
            ft.play();
        });
    }
}

