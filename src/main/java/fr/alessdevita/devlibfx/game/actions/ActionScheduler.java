package fr.alessdevita.devlibfx.game.actions;

import fr.alessdevita.devlibfx.game.core.GameContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Runs actions during TICK while game is PLAYING.
 */
public class ActionScheduler {

    private static class Entry {
        final GameAction action;
        boolean started;
        Entry(GameAction action) { this.action = action; }
    }

    private final List<Entry> actions = new ArrayList<>();

    public void schedule(GameAction action) {
        actions.add(new Entry(Objects.requireNonNull(action, "action")));
    }

    public void clear() {
        actions.clear();
    }

    public void tick(GameContext ctx, double dtSeconds) {
        for (Iterator<Entry> it = actions.iterator(); it.hasNext(); ) {
            Entry e = it.next();
            if (!e.started) {
                e.action.start(ctx);
                e.started = true;
            }
            e.action.update(ctx, dtSeconds);
            if (e.action.isFinished()) it.remove();
        }
    }
}

