package fr.alessdevita.devlibfx.sbc.bridge.adapters;

import fr.alessdevita.devlibfx.sbc.bridge.SystemInterface;
import fr.alessdevita.devlibfx.sbc.bridge.model.CommandHandle;
import fr.alessdevita.devlibfx.sbc.bridge.model.CommandSpec;
import fr.alessdevita.devlibfx.sbc.bridge.model.StreamType;
import fr.alessdevita.devlibfx.sbc.bridge.model.SystemLoad;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * OS abstraction layer.
 *
 * Implementations can override command execution semantics (shell, encoding, etc.).
 */
public abstract class SystemAdapter implements SystemInterface {

    private volatile long lastNetInBytes = -1L;
    private volatile long lastNetOutBytes = -1L;
    private volatile long lastNetSampleMillis = -1L;

    @Override
    public CommandHandle executeCommand(CommandSpec spec) throws Exception {
        Objects.requireNonNull(spec, "spec");
        if (spec.getCommand().isEmpty()) throw new IllegalArgumentException("command is empty");

        ProcessBuilder pb = new ProcessBuilder(spec.getCommand());
        if (spec.getWorkingDir() != null) pb.directory(spec.getWorkingDir().toFile());
        pb.environment().putAll(spec.getEnv());

        Process p = pb.start();
        CommandHandle handle = new CommandHandle(p);

        var executor = Executors.newFixedThreadPool(2, r -> {
            Thread t = new Thread(r, "SBC-CommandStream");
            t.setDaemon(true);
            return t;
        });

        Future<?> out = executor.submit(() -> drain(p.getInputStream(), handle, StreamType.STDOUT));
        Future<?> err = executor.submit(() -> drain(p.getErrorStream(), handle, StreamType.STDERR));

        // exit watcher
        Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "SBC-CommandExit");
            t.setDaemon(true);
            return t;
        }).submit(() -> {
            try {
                Duration to = spec.getTimeout();
                boolean finished;
                if (to == null) {
                    p.waitFor();
                    finished = true;
                } else {
                    finished = p.waitFor(to.toMillis(), TimeUnit.MILLISECONDS);
                }
                if (!finished) {
                    handle.emit(StreamType.STDERR, "[SBC] Timeout reached, terminating process...");
                    p.destroyForcibly();
                }

                int code = p.waitFor();
                handle.completeExit(code);
            } catch (Exception e) {
                handle.emit(StreamType.STDERR, "[SBC] Exit watcher error: " + e.getMessage());
                handle.completeExit(-1);
            } finally {
                try { out.cancel(true); } catch (Exception ignored) {}
                try { err.cancel(true); } catch (Exception ignored) {}
                try { executor.shutdownNow(); } catch (Exception ignored) {}
            }
        });

        return handle;
    }

    private static void drain(InputStream in, CommandHandle handle, StreamType type) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                handle.emit(type, line);
            }
        } catch (Exception e) {
            handle.emit(StreamType.STDERR, "[SBC] Stream error: " + e.getMessage());
        }
    }

    @Override
    public SystemLoad getSystemLoad() {
        // Cross-platform best-effort CPU + memory:
        // CPU via com.sun.management.OperatingSystemMXBean when available.
        double cpu = -1.0;
        try {
            var os = ManagementFactory.getOperatingSystemMXBean();
            if (os instanceof com.sun.management.OperatingSystemMXBean sun) {
                cpu = sun.getSystemCpuLoad(); // [0..1] or negative if not available
            }
        } catch (Throwable ignored) {
        }

        long total = -1;
        long used = -1;
        try {
            var rt = Runtime.getRuntime();
            total = rt.maxMemory();
            used = rt.totalMemory() - rt.freeMemory();
        } catch (Throwable ignored) {
        }

        long[] net = readNetworkBytesTotal();
        long inBps = -1L;
        long outBps = -1L;
        long now = System.currentTimeMillis();
        if (net != null && net.length >= 2) {
            long inBytes = net[0];
            long outBytes = net[1];
            if (lastNetSampleMillis > 0 && lastNetInBytes >= 0 && lastNetOutBytes >= 0) {
                long dtMs = Math.max(1L, now - lastNetSampleMillis);
                inBps = Math.max(0L, (inBytes - lastNetInBytes) * 1000L / dtMs);
                outBps = Math.max(0L, (outBytes - lastNetOutBytes) * 1000L / dtMs);
            }
            lastNetInBytes = inBytes;
            lastNetOutBytes = outBytes;
            lastNetSampleMillis = now;
        }

        return new SystemLoad(cpu, total, used, inBps, outBps);
    }

    /**
     * Returns total network bytes in/out since boot (or interface up), or null if unknown.
     * Implementations should sum over active interfaces and ignore loopback when possible.
     */
    protected long[] readNetworkBytesTotal() {
        return null;
    }

    @Override
    public boolean terminateProcess(long pid) {
        try {
            return java.lang.ProcessHandle.of(pid)
                    .map(ph -> {
                        if (!ph.isAlive()) return true;
                        boolean ok = ph.destroy();
                        if (!ok) ph.destroyForcibly();
                        return true;
                    })
                    .orElse(false);
        } catch (Throwable t) {
            return false;
        }
    }
}
