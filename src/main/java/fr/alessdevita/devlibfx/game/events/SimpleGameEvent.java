package fr.alessdevita.devlibfx.game.events;

import java.time.Instant;
import java.util.Objects;

public class SimpleGameEvent implements GameEvent {
    private final GameEventType type;
    private final Instant at;

    public SimpleGameEvent(GameEventType type) {
        this(type, Instant.now());
    }

    public SimpleGameEvent(GameEventType type, Instant at) {
        this.type = Objects.requireNonNull(type, "type");
        this.at = Objects.requireNonNull(at, "at");
    }

    @Override
    public GameEventType type() {
        return type;
    }

    @Override
    public Instant at() {
        return at;
    }
}

