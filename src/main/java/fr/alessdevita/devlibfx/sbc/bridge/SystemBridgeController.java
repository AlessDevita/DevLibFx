package fr.alessdevita.devlibfx.sbc.bridge;

import fr.alessdevita.devlibfx.sbc.bridge.adapters.LinuxAdapter;
import fr.alessdevita.devlibfx.sbc.bridge.adapters.MacOSAdapter;
import fr.alessdevita.devlibfx.sbc.bridge.adapters.SystemAdapter;
import fr.alessdevita.devlibfx.sbc.bridge.adapters.WindowsAdapter;

import java.util.Locale;

/**
 * Factory + entry point for the System Bridge Controller (SBC) bridge layer.
 */
public final class SystemBridgeController {
    private SystemBridgeController() {}

    public static SystemAdapter detectAdapter() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) return new WindowsAdapter();
        if (os.contains("mac")) return new MacOSAdapter();
        return new LinuxAdapter();
    }
}

