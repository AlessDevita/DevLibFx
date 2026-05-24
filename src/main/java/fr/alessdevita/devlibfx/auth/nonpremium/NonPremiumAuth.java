package fr.alessdevita.devlibfx.auth.nonpremium;

import java.time.Instant;
import java.util.UUID;

/**
 * Non-premium / offline authentication helper.
 * This is meant for local/offline play or private servers that accept offline identities.
 */
public final class NonPremiumAuth {
    private NonPremiumAuth() {}

    private static volatile NonPremiumSession session;

    public static NonPremiumSession login(String username) {
        NonPremiumProfile profile = new NonPremiumProfile(username);
        // Local-only tokens
        String clientToken = UUID.randomUUID().toString();
        String accessToken = UUID.randomUUID().toString();
        session = new NonPremiumSession(accessToken, clientToken, profile, Instant.now());
        return session;
    }

    public static void logout() {
        session = null;
    }

    public static NonPremiumSession getSession() {
        return session;
    }
}

