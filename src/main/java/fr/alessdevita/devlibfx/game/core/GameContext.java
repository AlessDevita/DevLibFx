package fr.alessdevita.devlibfx.game.core;

import fr.alessdevita.devlibfx.game.events.GameEventBus;
import fr.alessdevita.devlibfx.game.input.InputState;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GameContext {
    private final InputState input;
    private final GameEventBus events;
    private final Map<String, Object> data = new ConcurrentHashMap<>();

    public GameContext(InputState input, GameEventBus events) {
        this.input = input;
        this.events = events;
    }

    public InputState input() { return input; }
    public GameEventBus events() { return events; }
    public Map<String, Object> data() { return data; }
}

