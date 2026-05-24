package fr.alessdevita.devlibfx.game.ecs;

import fr.alessdevita.devlibfx.game.core.GameContext;

/**
 * System executed during the game tick.
 */
public interface EcsSystem {
    default void onAdded(World world) {}
    default void onRemoved(World world) {}
    void update(World world, GameContext ctx, double dtSeconds);
}

