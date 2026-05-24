package fr.alessdevita.devlibfx.ui.control;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Stylized virtual keyboard overlay. You can bind it to a TextInputControl
 * or use onText callback to feed commands elsewhere.
 */
public class VirtualKeyboardInput extends StackPane {

    private Consumer<String> onText = s -> {};
    private TextInputControl boundInput;

    private boolean shifted = false;

    public VirtualKeyboardInput() {
        setVisible(false);
        setManaged(false);
        setPickOnBounds(false);
        setStyle("-fx-background-color: rgba(10,20,26,0.72); -fx-border-color: rgba(120,235,255,0.28); -fx-border-radius: 8; -fx-background-radius: 8;");
        setPadding(new Insets(10));

        GridPane grid = new GridPane();
        grid.setHgap(6);
        grid.setVgap(6);
        grid.setAlignment(Pos.CENTER);

        List<List<String>> rows = List.of(
                List.of("1","2","3","4","5","6","7","8","9","0","<-"),
                List.of("q","w","e","r","t","y","u","i","o","p"),
                List.of("a","s","d","f","g","h","j","k","l"),
                List.of("^","z","x","c","v","b","n","m",".","/"),
                List.of("SPACE","ENTER","CLOSE")
        );

        int r = 0;
        for (List<String> row : rows) {
            int c = 0;
            for (String key : row) {
                Button b = makeKey(key);
                double w = switch (key) {
                    case "SPACE" -> 240;
                    case "ENTER" -> 120;
                    case "CLOSE" -> 120;
                    case "<-" -> 56;
                    default -> 42;
                };
                b.setMinWidth(w);
                b.setPrefWidth(w);
                b.setMinHeight(34);
                b.setPrefHeight(34);
                grid.add(b, c, r);
                c++;
            }
            r++;
        }

        getChildren().add(grid);
    }

    private Button makeKey(String key) {
        Button b = new Button(key.toUpperCase());
        b.setStyle("-fx-background-color: rgba(12,26,34,0.75); -fx-text-fill: rgba(200,250,255,0.92); " +
                "-fx-border-color: rgba(120,235,255,0.35); -fx-border-radius: 6; -fx-background-radius: 6;");
        b.setOnAction(e -> handleKey(key));
        return b;
    }

    private void handleKey(String key) {
        switch (key) {
            case "CLOSE" -> setVisible(false);
            case "ENTER" -> emit("\n");
            case "SPACE" -> emit(" ");
            case "<-" -> backspace();
            case "^" -> shifted = !shifted;
            default -> emit(shifted ? key.toUpperCase() : key);
        }
    }

    private void emit(String s) {
        if (boundInput != null) {
            boundInput.appendText(s);
        } else {
            onText.accept(s);
        }
    }

    private void backspace() {
        if (boundInput == null) return;
        String t = boundInput.getText();
        if (t == null || t.isEmpty()) return;
        boundInput.setText(t.substring(0, t.length() - 1));
        boundInput.positionCaret(boundInput.getText().length());
    }

    public void bindTo(TextInputControl input) {
        this.boundInput = Objects.requireNonNull(input, "input");
    }

    public void setOnText(Consumer<String> onText) {
        this.onText = Objects.requireNonNull(onText, "onText");
    }

    public void toggle() {
        setVisible(!isVisible());
    }
}

