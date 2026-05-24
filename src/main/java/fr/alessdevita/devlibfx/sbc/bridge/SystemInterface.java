package fr.alessdevita.devlibfx.sbc.bridge;

import fr.alessdevita.devlibfx.sbc.bridge.model.CommandHandle;
import fr.alessdevita.devlibfx.sbc.bridge.model.CommandSpec;
import fr.alessdevita.devlibfx.sbc.bridge.model.SystemLoad;

/**
 * Standard system bridge API (cross-platform).
 */
public interface SystemInterface {

    /**
     * Execute a native command and stream STDOUT/STDERR via the provided handle listeners.
     */
    CommandHandle executeCommand(CommandSpec spec) throws Exception;

    /**
     * Returns current system load snapshot (cross-platform best-effort).
     */
    SystemLoad getSystemLoad();

    /**
     * Terminates a process by PID (best-effort). Returns true if a termination signal was sent.
     */
    boolean terminateProcess(long pid);
}

