package fr.alessdevita.devlibfx.game.actions;

import fr.alessdevita.devlibfx.game.core.GameContext;

import java.util.Objects;

public class RunnableAction implements GameAction {
    private final Runnable runnable;
    private boolean done = false;

    public RunnableAction(Runnable runnable) {
        this.runnable = Objects.requireNonNull(runnable, "runnable");
    }

    @Override
    public void start(GameContext ctx) {
        runnable.run();
        done = true;
    }

    @Override
    public void update(GameContext ctx, double dtSeconds) {
        // no-op
    }

    @Override
    public boolean isFinished() {
        return done;
    }
}

