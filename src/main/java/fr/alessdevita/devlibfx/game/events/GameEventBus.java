package fr.alessdevita.devlibfx.game.events;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Tiny in-process event bus for game/app logic.
 */
public class GameEventBus {

    private final Map<GameEventType, CopyOnWriteArrayList<GameEventListener<? extends GameEvent>>> listeners = new ConcurrentHashMap<>();

    public <T extends GameEvent> Subscription on(GameEventType type, GameEventListener<T> listener) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(listener, "listener");
        listeners.computeIfAbsent(type, k -> new CopyOnWriteArrayList<>()).add(listener);
        return () -> listeners.getOrDefault(type, new CopyOnWriteArrayList<>()).remove(listener);
    }

    @SuppressWarnings("unchecked")
    public void emit(GameEvent event) {
        Objects.requireNonNull(event, "event");
        List<GameEventListener<? extends GameEvent>> ls = listeners.get(event.type());
        if (ls == null) return;
        for (GameEventListener<? extends GameEvent> l : ls) {
            ((GameEventListener<GameEvent>) l).onEvent(event);
        }
    }

    @FunctionalInterface
    public interface Subscription {
        void unsubscribe();
    }
}

