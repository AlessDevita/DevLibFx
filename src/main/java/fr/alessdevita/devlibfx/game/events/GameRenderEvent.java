package fr.alessdevita.devlibfx.game.events;

import java.time.Instant;

public class GameRenderEvent extends SimpleGameEvent {
    private final double alpha;

    public GameRenderEvent(double alpha) {
        super(GameEventType.RENDER, Instant.now());
        this.alpha = alpha;
    }

    public double alpha() {
        return alpha;
    }
}

