package fr.alessdevita.devlibfx.game.input;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

import fr.alessdevita.devlibfx.game.events.GameEventBus;
import fr.alessdevita.devlibfx.game.events.GameEventType;
import fr.alessdevita.devlibfx.game.events.InputEvent;

/**
 * Lightweight input snapshot for JavaFX games/apps.
 */
public class InputState {

    private final Set<KeyCode> keysDown = Collections.synchronizedSet(EnumSet.noneOf(KeyCode.class));
    private final Set<MouseButton> mouseDown = Collections.synchronizedSet(EnumSet.noneOf(MouseButton.class));

    private volatile double mouseX;
    private volatile double mouseY;

    public void attach(Scene scene) {
        Objects.requireNonNull(scene, "scene");

        scene.setOnKeyPressed(e -> keysDown.add(e.getCode()));
        scene.setOnKeyReleased(e -> keysDown.remove(e.getCode()));

        scene.setOnMousePressed(e -> mouseDown.add(e.getButton()));
        scene.setOnMouseReleased(e -> mouseDown.remove(e.getButton()));
        scene.setOnMouseMoved(e -> {
            mouseX = e.getX();
            mouseY = e.getY();
        });
        scene.setOnMouseDragged(e -> {
            mouseX = e.getX();
            mouseY = e.getY();
        });
    }

    /**
     * Same as attach(scene) but also emits input events on the provided bus.
     */
    public void attach(Scene scene, GameEventBus bus) {
        Objects.requireNonNull(scene, "scene");
        Objects.requireNonNull(bus, "bus");

        scene.setOnKeyPressed(e -> {
            keysDown.add(e.getCode());
            bus.emit(new InputEvent(GameEventType.INPUT_KEY_DOWN, e.getCode(), null, mouseX, mouseY));
        });
        scene.setOnKeyReleased(e -> {
            keysDown.remove(e.getCode());
            bus.emit(new InputEvent(GameEventType.INPUT_KEY_UP, e.getCode(), null, mouseX, mouseY));
        });

        scene.setOnMousePressed(e -> {
            mouseDown.add(e.getButton());
            bus.emit(new InputEvent(GameEventType.INPUT_MOUSE_DOWN, null, e.getButton(), e.getX(), e.getY()));
        });
        scene.setOnMouseReleased(e -> {
            mouseDown.remove(e.getButton());
            bus.emit(new InputEvent(GameEventType.INPUT_MOUSE_UP, null, e.getButton(), e.getX(), e.getY()));
        });
        scene.setOnMouseMoved(e -> {
            mouseX = e.getX();
            mouseY = e.getY();
            bus.emit(new InputEvent(GameEventType.INPUT_MOUSE_MOVE, null, null, mouseX, mouseY));
        });
        scene.setOnMouseDragged(e -> {
            mouseX = e.getX();
            mouseY = e.getY();
            bus.emit(new InputEvent(GameEventType.INPUT_MOUSE_MOVE, null, null, mouseX, mouseY));
        });
    }

    public boolean isKeyDown(KeyCode key) {
        return keysDown.contains(key);
    }

    public boolean isMouseDown(MouseButton button) {
        return mouseDown.contains(button);
    }

    public double getMouseX() {
        return mouseX;
    }

    public double getMouseY() {
        return mouseY;
    }
}
