package fr.alessdevita.devlibfx.sbc.ui.terminal;

import fr.alessdevita.devlibfx.sbc.bridge.model.CommandHandle;
import fr.alessdevita.devlibfx.sbc.bridge.model.StreamType;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Terminal view with simple syntax highlighting.
 * You can connect it to a CommandHandle to stream output in real time.
 */
public class CommandTerminalView extends BorderPane {

    private final ScrollPane scroll = new ScrollPane();
    private final TextFlow flow = new TextFlow();

    private TerminalStyle style = TerminalStyle.jarvisDefault();
    private int maxLines = 1200;
    private boolean showTimestamp = true;

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("HH:mm:ss");

    public CommandTerminalView() {
        setStyle("-fx-background-color: rgba(10,20,26,0.55); -fx-border-color: rgba(120,235,255,0.25);");

        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPadding(new Insets(8));
        scroll.setContent(flow);

        flow.setLineSpacing(1);
        setCenter(scroll);
    }

    public void appendCommand(List<String> command) {
        String cmd = String.join(" ", command == null ? List.of() : command);
        String prefix = showTimestamp ? ("[" + LocalTime.now().format(TS) + "] ") : "";
        append(style.getPromptColor(), prefix + "sbc> ");
        append(style.getCommandColor(), cmd + "\n");
        autoscroll();
    }

    public void appendInfo(String text) {
        String prefix = showTimestamp ? ("[" + LocalTime.now().format(TS) + "] ") : "";
        append(style.getInfoColor(), prefix + text + "\n");
        autoscroll();
    }

    public void connect(CommandHandle handle) {
        if (handle == null) return;
        handle.addListener((type, line) -> Platform.runLater(() -> {
            Color c = (type == StreamType.STDERR) ? style.getStderrColor() : style.getStdoutColor();
            append(c, line + "\n");
            trim();
            autoscroll();
        }));
        handle.onExit().thenAccept(code -> Platform.runLater(() -> appendInfo("process exited: " + code)));
    }

    private void append(Color color, String text) {
        Text t = new Text(text == null ? "" : text);
        t.setFill(color);
        t.setFont(Font.font("Consolas", 12));
        flow.getChildren().add(t);
        trim();
    }

    private void trim() {
        while (flow.getChildren().size() > maxLines) flow.getChildren().remove(0);
    }

    private void autoscroll() {
        scroll.layout();
        scroll.setVvalue(1.0);
    }

    public void setStyle(TerminalStyle style) {
        if (style != null) this.style = style;
    }

    public void setMaxLines(int maxLines) {
        this.maxLines = Math.max(100, maxLines);
    }

    public void setShowTimestamp(boolean showTimestamp) {
        this.showTimestamp = showTimestamp;
    }
}

