package fr.alessdevita.devlibfx.game.events;

import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;

import java.time.Instant;

public class InputEvent extends SimpleGameEvent {
    private final KeyCode key;
    private final MouseButton mouseButton;
    private final double x;
    private final double y;

    public InputEvent(GameEventType type, KeyCode key, MouseButton mouseButton, double x, double y) {
        super(type, Instant.now());
        this.key = key;
        this.mouseButton = mouseButton;
        this.x = x;
        this.y = y;
    }

    public KeyCode key() {
        return key;
    }

    public MouseButton mouseButton() {
        return mouseButton;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }
}

