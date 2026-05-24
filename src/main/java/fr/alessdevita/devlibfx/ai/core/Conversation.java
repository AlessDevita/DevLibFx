package fr.alessdevita.devlibfx.ai.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A mutable conversation transcript.
 */
public class Conversation {

    private final List<ChatMessage> messages = new ArrayList<>();

    public void add(ChatMessage message) {
        messages.add(Objects.requireNonNull(message, "message"));
    }

    public void add(Role role, String content) {
        add(new ChatMessage(role, content));
    }

    public List<ChatMessage> getMessages() {
        return Collections.unmodifiableList(messages);
    }
}

