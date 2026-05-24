package fr.alessdevita.devlibfx.sbc.ui.notifications;

import javafx.scene.paint.Color;

public class HudNotification {
    private final String title;
    private final String message;
    private final Color color;

    public HudNotification(String title, String message, Color color) {
        this.title = title == null ? "" : title;
        this.message = message == null ? "" : message;
        this.color = color == null ? Color.rgb(110, 230, 255, 0.85) : color;
    }

    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public Color getColor() { return color; }
}

