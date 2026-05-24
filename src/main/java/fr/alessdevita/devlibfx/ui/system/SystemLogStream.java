package fr.alessdevita.devlibfx.ui.system;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Fast scrolling log stream with level colors.
 * Intended for "system console" style UIs.
 */
public class SystemLogStream extends VBox {

    public enum Level {
        NORMAL,
        WARNING,
        CRITICAL
    }

    private final ScrollPane scroll = new ScrollPane();
    private final TextFlow flow = new TextFlow();

    private int maxLines = 500;
    private boolean showTimestamp = true;

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("HH:mm:ss");

    public SystemLogStream() {
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPadding(new Insets(6));
        scroll.setContent(flow);

        flow.setLineSpacing(1);

        getChildren().add(scroll);
    }

    public void append(Level level, String message) {
        if (message == null) message = "";
        String finalMessage = message;
        Platform.runLater(() -> {
            Color c = switch (level == null ? Level.NORMAL : level) {
                case NORMAL -> Color.rgb(140, 255, 180);
                case WARNING -> Color.rgb(255, 185, 80);
                case CRITICAL -> Color.rgb(255, 95, 95);
            };

            String prefix = showTimestamp ? ("[" + LocalTime.now().format(TS) + "] ") : "";
            Text t = new Text(prefix + finalMessage + "\n");
            t.setFill(c);
            t.setFont(Font.font("Consolas", 12));
            flow.getChildren().add(t);

            // Trim
            while (flow.getChildren().size() > maxLines) {
                flow.getChildren().remove(0);
            }

            // Auto-scroll to bottom
            scroll.layout();
            scroll.setVvalue(1.0);
        });
    }

    public void clear() {
        Platform.runLater(() -> flow.getChildren().clear());
    }

    public void setMaxLines(int maxLines) {
        this.maxLines = Math.max(10, maxLines);
    }

    public void setShowTimestamp(boolean showTimestamp) {
        this.showTimestamp = showTimestamp;
    }
}

