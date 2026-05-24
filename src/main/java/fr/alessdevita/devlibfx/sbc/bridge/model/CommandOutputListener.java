package fr.alessdevita.devlibfx.sbc.bridge.model;

@FunctionalInterface
public interface CommandOutputListener {
    void onLine(StreamType type, String line);
}

