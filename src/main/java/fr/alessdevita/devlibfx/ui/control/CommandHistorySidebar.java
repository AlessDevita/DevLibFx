package fr.alessdevita.devlibfx.ui.control;

import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Retractable sidebar that keeps a timestamped history of commands.
 */
public class CommandHistorySidebar extends BorderPane {

    private final VBox lines = new VBox(2);
    private final ScrollPane scroll = new ScrollPane(lines);
    private final Button toggle = new Button(">");

    private boolean open = true;
    private double sidebarWidth = 320.0;
    private int maxLines = 300;

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("HH:mm:ss");

    public CommandHistorySidebar() {
        setPrefWidth(sidebarWidth);
        setMinWidth(sidebarWidth);
        setMaxWidth(sidebarWidth);

        setStyle("-fx-background-color: rgba(10,20,26,0.65); -fx-border-color: rgba(120,235,255,0.25);");

        Label title = new Label("COMMAND HISTORY");
        title.setTextFill(Color.rgb(200, 250, 255, 0.92));
        title.setFont(Font.font("Segoe UI Semibold", 12));

        toggle.setMinSize(26, 26);
        toggle.setStyle("-fx-background-color: rgba(12,26,34,0.75); -fx-text-fill: rgba(200,250,255,0.92); " +
                "-fx-border-color: rgba(120,235,255,0.35); -fx-border-radius: 6; -fx-background-radius: 6;");
        toggle.setOnAction(e -> setOpen(!open));

        HBox top = new HBox(8, title);
        HBox spacer = new HBox();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        top.getChildren().addAll(spacer, toggle);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(8, 10, 8, 10));

        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPadding(new Insets(6));
        scroll.setContent(lines);

        setTop(top);
        setCenter(scroll);
    }

    public void addCommand(String cmd) {
        String s = cmd == null ? "" : cmd;
        Platform.runLater(() -> {
            Label l = new Label("[" + LocalTime.now().format(TS) + "] " + s);
            l.setFont(Font.font("Consolas", 12));
            l.setTextFill(Color.rgb(160, 245, 200, 0.92));
            lines.getChildren().add(l);
            while (lines.getChildren().size() > maxLines) lines.getChildren().remove(0);
            scroll.layout();
            scroll.setVvalue(1.0);
        });
    }

    public void clear() {
        Platform.runLater(() -> lines.getChildren().clear());
    }

    public void setOpen(boolean open) {
        if (this.open == open) return;
        this.open = open;
        toggle.setText(open ? ">" : "<");

        TranslateTransition tt = new TranslateTransition(Duration.millis(160), this);
        tt.setToX(open ? 0.0 : -(sidebarWidth - 30.0));
        tt.play();
    }

    public boolean isOpen() {
        return open;
    }

    public void setSidebarWidth(double sidebarWidth) {
        this.sidebarWidth = Math.max(160.0, sidebarWidth);
        setPrefWidth(this.sidebarWidth);
        setMinWidth(this.sidebarWidth);
        setMaxWidth(this.sidebarWidth);
    }

    public void setMaxLines(int maxLines) {
        this.maxLines = Math.max(50, maxLines);
    }
}

