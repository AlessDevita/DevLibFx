package fr.alessdevita.devlibfx.game.actions;

import fr.alessdevita.devlibfx.game.core.GameContext;

public class DelayAction implements GameAction {
    private final double seconds;
    private double elapsed = 0.0;

    public DelayAction(double seconds) {
        this.seconds = Math.max(0.0, seconds);
    }

    @Override
    public void start(GameContext ctx) {
        elapsed = 0.0;
    }

    @Override
    public void update(GameContext ctx, double dtSeconds) {
        elapsed += Math.max(0.0, dtSeconds);
    }

    @Override
    public boolean isFinished() {
        return elapsed >= seconds;
    }
}

