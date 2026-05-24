package fr.alessdevita.devlibfx.sbc.ui;

import javafx.geometry.Insets;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

/**
 * A translucent, "glass pane" overlay container.
 * This doesn't blur the desktop behind (JavaFX can't do that without native capture),
 * but it provides the Jarvis-like frosted-glass look.
 */
public class GlassOverlayPanel extends StackPane {

    public GlassOverlayPanel() {
        setPadding(new Insets(12));
        setPickOnBounds(true);

        setBackground(new Background(new BackgroundFill(
                Color.rgb(10, 20, 26, 0.55),
                new CornerRadii(10),
                Insets.EMPTY
        )));
        setStyle("-fx-border-color: rgba(120,235,255,0.25); -fx-border-radius: 10;");

        GaussianBlur blur = new GaussianBlur(8);
        setEffect(blur);

        DropShadow ds = new DropShadow();
        ds.setRadius(18);
        ds.setSpread(0.05);
        ds.setColor(Color.rgb(0, 0, 0, 0.55));
        blur.setInput(ds);
    }
}

