package fr.alessdevita.devlibfx.sbc.bridge.model;

import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

public class CommandHandle {

    private final Process process;
    private final Instant startedAt = Instant.now();
    private final CopyOnWriteArrayList<CommandOutputListener> listeners = new CopyOnWriteArrayList<>();
    private final CompletableFuture<Integer> exitCode = new CompletableFuture<>();
    private final AtomicBoolean closed = new AtomicBoolean(false);

    public CommandHandle(Process process) {
        this.process = Objects.requireNonNull(process, "process");
    }

    public long getPid() {
        return process.pid();
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public CompletableFuture<Integer> onExit() {
        return exitCode;
    }

    public void completeExit(int code) {
        exitCode.complete(code);
    }

    public void addListener(CommandOutputListener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void emit(StreamType type, String line) {
        for (CommandOutputListener l : listeners) {
            l.onLine(type, line);
        }
    }

    public boolean destroy() {
        if (closed.compareAndSet(false, true)) {
            process.destroy();
            return true;
        }
        return false;
    }

    public boolean destroyForcibly() {
        if (closed.compareAndSet(false, true)) {
            process.destroyForcibly();
            return true;
        }
        return false;
    }
}
