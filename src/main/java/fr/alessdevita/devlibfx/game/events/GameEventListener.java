package fr.alessdevita.devlibfx.game.events;

@FunctionalInterface
public interface GameEventListener<T extends GameEvent> {
    void onEvent(T event);
}

