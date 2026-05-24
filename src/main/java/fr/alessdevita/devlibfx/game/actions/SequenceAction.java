package fr.alessdevita.devlibfx.game.actions;

import fr.alessdevita.devlibfx.game.core.GameContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SequenceAction implements GameAction {
    private final List<GameAction> actions = new ArrayList<>();
    private int idx = 0;
    private boolean started = false;

    public SequenceAction(List<GameAction> actions) {
        if (actions != null) this.actions.addAll(actions);
    }

    public static SequenceAction of(GameAction... actions) {
        List<GameAction> list = new ArrayList<>();
        if (actions != null) {
            for (GameAction a : actions) list.add(Objects.requireNonNull(a, "action"));
        }
        return new SequenceAction(list);
    }

    @Override
    public void start(GameContext ctx) {
        idx = 0;
        started = true;
        if (!actions.isEmpty()) actions.get(0).start(ctx);
    }

    @Override
    public void update(GameContext ctx, double dtSeconds) {
        if (!started) start(ctx);
        if (idx >= actions.size()) return;

        GameAction cur = actions.get(idx);
        cur.update(ctx, dtSeconds);
        if (cur.isFinished()) {
            idx++;
            if (idx < actions.size()) actions.get(idx).start(ctx);
        }
    }

    @Override
    public boolean isFinished() {
        return idx >= actions.size();
    }
}

