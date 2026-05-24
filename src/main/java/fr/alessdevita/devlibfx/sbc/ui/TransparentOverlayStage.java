package fr.alessdevita.devlibfx.sbc.ui;

import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Helper for Jarvis-like transparent overlay windows.
 *
 * Note: To see the transparent stage, the Scene fill must be TRANSPARENT as well.
 */
public final class TransparentOverlayStage {
    private TransparentOverlayStage() {}

    public static void configure(Stage stage, Scene scene) {
        stage.initStyle(StageStyle.TRANSPARENT);
        scene.setFill(Color.TRANSPARENT);
    }
}

