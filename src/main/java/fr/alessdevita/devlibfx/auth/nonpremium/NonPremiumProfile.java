package fr.alessdevita.devlibfx.auth.nonpremium;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

/**
 * Offline / non-premium profile.
 * UUID is derived from name (stable) like many offline-mode implementations.
 */
public class NonPremiumProfile implements Serializable {

    private final String name;
    private final UUID uuid;

    public NonPremiumProfile(String name) {
        this.name = sanitizeName(name);
        this.uuid = offlineUuid(this.name);
    }

    public String getName() {
        return name;
    }

    public UUID getUUID() {
        return uuid;
    }

    /**
     * Offline UUID derivation ("OfflinePlayer:" + name).
     */
    public static UUID offlineUuid(String name) {
        String n = sanitizeName(name);
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + n).getBytes(StandardCharsets.UTF_8));
    }

    private static String sanitizeName(String name) {
        String n = Objects.requireNonNull(name, "name").trim();
        if (n.isEmpty()) throw new IllegalArgumentException("username is empty");
        if (n.length() > 32) throw new IllegalArgumentException("username too long (max 32)");
        // conservative: letters, numbers, underscore, dash, dot
        if (!n.matches("[A-Za-z0-9_.-]+")) throw new IllegalArgumentException("username contains invalid characters");
        return n;
    }
}

