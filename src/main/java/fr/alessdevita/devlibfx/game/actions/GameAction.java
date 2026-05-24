package fr.alessdevita.devlibfx.game.actions;

import fr.alessdevita.devlibfx.game.core.GameContext;

/**
 * A scheduled action (cutscene step, delayed command, scripted behavior).
 */
public interface GameAction {
    void start(GameContext ctx);
    void update(GameContext ctx, double dtSeconds);
    boolean isFinished();
}

