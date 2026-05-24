package fr.alessdevita.devlibfx.ai.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryMemoryStore implements MemoryStore {

    private final Map<String, List<ChatMessage>> conversations = new ConcurrentHashMap<>();

    @Override
    public void append(String conversationId, ChatMessage message) {
        Objects.requireNonNull(conversationId, "conversationId");
        Objects.requireNonNull(message, "message");
        conversations.computeIfAbsent(conversationId, id -> Collections.synchronizedList(new ArrayList<>())).add(message);
    }

    @Override
    public List<ChatMessage> readAll(String conversationId) {
        Objects.requireNonNull(conversationId, "conversationId");
        List<ChatMessage> list = conversations.get(conversationId);
        if (list == null) return List.of();
        synchronized (list) {
            return List.copyOf(list);
        }
    }

    @Override
    public void clear(String conversationId) {
        Objects.requireNonNull(conversationId, "conversationId");
        conversations.remove(conversationId);
    }
}

