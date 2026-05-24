package fr.alessdevita.devlibfx.auth.nonpremium;

import java.time.Instant;
import java.util.Objects;

/**
 * Offline session for non-premium auth.
 * accessToken here is local-only (not valid for any external auth server).
 */
public class NonPremiumSession {

    private final String accessToken;
    private final String clientToken;
    private final NonPremiumProfile profile;
    private final Instant createdAt;

    public NonPremiumSession(String accessToken, String clientToken, NonPremiumProfile profile, Instant createdAt) {
        this.accessToken = Objects.requireNonNull(accessToken, "accessToken");
        this.clientToken = Objects.requireNonNull(clientToken, "clientToken");
        this.profile = Objects.requireNonNull(profile, "profile");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getClientToken() {
        return clientToken;
    }

    public NonPremiumProfile getProfile() {
        return profile;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

