package fr.alessdevita.devlibfx.game.ecs;

import fr.alessdevita.devlibfx.game.core.GameContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Owns World + systems list, executes them each tick.
 */
public class EcsEngine {

    private final World world = new World();
    private final List<EcsSystem> systems = new ArrayList<>();

    public World world() {
        return world;
    }

    public EcsEngine addSystem(EcsSystem system) {
        Objects.requireNonNull(system, "system");
        systems.add(system);
        system.onAdded(world);
        return this;
    }

    public void removeSystem(EcsSystem system) {
        if (system == null) return;
        if (systems.remove(system)) system.onRemoved(world);
    }

    public void clearSystems() {
        for (EcsSystem s : systems) s.onRemoved(world);
        systems.clear();
    }

    public void update(GameContext ctx, double dtSeconds) {
        for (EcsSystem s : systems) {
            s.update(world, ctx, dtSeconds);
        }
    }
}

