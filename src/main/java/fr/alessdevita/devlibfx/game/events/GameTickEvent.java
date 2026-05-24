package fr.alessdevita.devlibfx.game.events;

import java.time.Instant;

public class GameTickEvent extends SimpleGameEvent {
    private final double dtSeconds;

    public GameTickEvent(double dtSeconds) {
        super(GameEventType.TICK, Instant.now());
        this.dtSeconds = dtSeconds;
    }

    public double dtSeconds() {
        return dtSeconds;
    }
}

