package fr.alessdevita.devlibfx.ai.core;

import java.time.Instant;
import java.util.Objects;

public class ChatMessage {

    private final Role role;
    private final String content;
    private final Instant timestamp;

    public ChatMessage(Role role, String content) {
        this(role, content, Instant.now());
    }

    public ChatMessage(Role role, String content, Instant timestamp) {
        this.role = Objects.requireNonNull(role, "role");
        this.content = Objects.requireNonNull(content, "content");
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
    }

    public Role getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}

