package fr.alessdevita.devlibfx.game.core;

import fr.alessdevita.devlibfx.game.actions.ActionScheduler;
import fr.alessdevita.devlibfx.game.ecs.EcsEngine;
import fr.alessdevita.devlibfx.game.events.GameEventBus;
import fr.alessdevita.devlibfx.game.events.GameRenderEvent;
import fr.alessdevita.devlibfx.game.events.GameTickEvent;
import fr.alessdevita.devlibfx.game.events.SimpleGameEvent;
import fr.alessdevita.devlibfx.game.events.GameEventType;
import fr.alessdevita.devlibfx.game.input.InputState;
import fr.alessdevita.devlibfx.game.loop.FixedTimestepLoop;
import fr.alessdevita.devlibfx.game.loop.GameLoop;
import javafx.scene.Scene;

import java.util.Objects;

/**
 * Game "engine" glue: loop + state + event bus + scheduler.
 * Provides common actions: play/pause/resume/stop and input wiring.
 */
public class GameController {

    private final GameEventBus events = new GameEventBus();
    private final InputState input = new InputState();
    private final GameContext ctx = new GameContext(input, events);
    private final ActionScheduler scheduler = new ActionScheduler();
    private EcsEngine ecs;

    private final GameLoop loop;
    private GameState state = GameState.STOPPED;

    public GameController(double fixedDtSeconds) {
        FixedTimestepLoop fxLoop = new FixedTimestepLoop(
                fixedDtSeconds,
                dt -> {
                    if (state != GameState.PLAYING) return;
                    if (ecs != null) ecs.update(ctx, dt);
                    scheduler.tick(ctx, dt);
                    events.emit(new GameTickEvent(dt));
                },
                alpha -> events.emit(new GameRenderEvent(alpha))
        );
        this.loop = fxLoop;
    }

    public GameEventBus events() { return events; }
    public InputState input() { return input; }
    public GameContext context() { return ctx; }
    public ActionScheduler scheduler() { return scheduler; }
    public GameState state() { return state; }
    public EcsEngine ecs() { return ecs; }

    /**
     * Attach an ECS engine to be updated on each tick (before scheduler + TICK event).
     */
    public void setEcsEngine(EcsEngine ecs) {
        this.ecs = ecs;
    }

    public void attach(Scene scene) {
        Objects.requireNonNull(scene, "scene");
        input.attach(scene, events);
    }

    public void play() {
        if (state == GameState.PLAYING) return;
        state = GameState.PLAYING;
        events.emit(new SimpleGameEvent(GameEventType.PLAY));
        if (!loop.isRunning()) loop.start();
    }

    public void pause() {
        if (state != GameState.PLAYING) return;
        state = GameState.PAUSED;
        events.emit(new SimpleGameEvent(GameEventType.PAUSE));
    }

    public void resume() {
        if (state != GameState.PAUSED) return;
        state = GameState.PLAYING;
        events.emit(new SimpleGameEvent(GameEventType.RESUME));
    }

    public void stop() {
        if (state == GameState.STOPPED) return;
        state = GameState.STOPPED;
        events.emit(new SimpleGameEvent(GameEventType.STOP));
        loop.stop();
        scheduler.clear();
    }

    public void togglePause() {
        if (state == GameState.PLAYING) pause();
        else if (state == GameState.PAUSED) resume();
    }
}
