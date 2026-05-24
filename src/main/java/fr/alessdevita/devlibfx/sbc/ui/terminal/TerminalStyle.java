package fr.alessdevita.devlibfx.sbc.ui.terminal;

import javafx.scene.paint.Color;

public class TerminalStyle {
    private final Color promptColor;
    private final Color commandColor;
    private final Color stdoutColor;
    private final Color stderrColor;
    private final Color infoColor;

    public TerminalStyle(Color promptColor, Color commandColor, Color stdoutColor, Color stderrColor, Color infoColor) {
        this.promptColor = promptColor;
        this.commandColor = commandColor;
        this.stdoutColor = stdoutColor;
        this.stderrColor = stderrColor;
        this.infoColor = infoColor;
    }

    public static TerminalStyle jarvisDefault() {
        return new TerminalStyle(
                Color.rgb(120, 235, 255, 0.95),
                Color.rgb(200, 250, 255, 0.92),
                Color.rgb(160, 245, 200, 0.92),
                Color.rgb(255, 95, 95, 0.92),
                Color.rgb(255, 185, 80, 0.92)
        );
    }

    public Color getPromptColor() { return promptColor; }
    public Color getCommandColor() { return commandColor; }
    public Color getStdoutColor() { return stdoutColor; }
    public Color getStderrColor() { return stderrColor; }
    public Color getInfoColor() { return infoColor; }
}

