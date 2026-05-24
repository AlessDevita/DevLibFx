package fr.alessdevita.devlibfx.game.events;

import java.time.Instant;

public interface GameEvent {
    GameEventType type();
    Instant at();
}

