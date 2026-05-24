package fr.alessdevita.devlibfx.ui.ai;

import fr.alessdevita.devlibfx.ui.system.SystemLogStream;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.util.Locale;

/**
 * Log panel with basic filtering by level + text search.
 * Internally uses SystemLogStream for rendering.
 */
public class DiagnosticLogPanel extends BorderPane {

    private final SystemLogStream stream = new SystemLogStream();
    private final TextField search = new TextField();
    private final CheckBox normal = new CheckBox("Normal");
    private final CheckBox warning = new CheckBox("Warning");
    private final CheckBox critical = new CheckBox("Critical");

    public DiagnosticLogPanel() {
        setStyle("-fx-background-color: rgba(10,20,26,0.65); -fx-border-color: rgba(120,235,255,0.25);");

        search.setPromptText("filter...");
        search.setStyle("-fx-background-color: rgba(12,26,34,0.75); -fx-text-fill: rgba(200,250,255,0.92); " +
                "-fx-border-color: rgba(120,235,255,0.25); -fx-border-radius: 6; -fx-background-radius: 6;");

        normal.setSelected(true);
        warning.setSelected(true);
        critical.setSelected(true);
        for (CheckBox cb : new CheckBox[]{normal, warning, critical}) {
            cb.setStyle("-fx-text-fill: rgba(200,250,255,0.85);");
        }

        HBox top = new HBox(10, search, normal, warning, critical);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(8, 10, 8, 10));
        setTop(top);
        setCenter(stream);
    }

    public void append(SystemLogStream.Level level, String message) {
        if (!isEnabledLevel(level)) return;
        String q = search.getText();
        if (q != null && !q.isBlank()) {
            String s = message == null ? "" : message;
            if (!s.toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT))) return;
        }
        stream.append(level, message);
    }

    private boolean isEnabledLevel(SystemLogStream.Level level) {
        if (level == null) return normal.isSelected();
        return switch (level) {
            case NORMAL -> normal.isSelected();
            case WARNING -> warning.isSelected();
            case CRITICAL -> critical.isSelected();
        };
    }

    public void clear() {
        stream.clear();
    }

    public SystemLogStream getStream() {
        return stream;
    }
}

