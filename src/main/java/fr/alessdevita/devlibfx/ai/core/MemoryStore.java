package fr.alessdevita.devlibfx.ai.core;

import java.util.List;

/**
 * Simple conversation memory abstraction.
 * Implementations can be in-memory, file-based, database-backed, etc.
 */
public interface MemoryStore {
    void append(String conversationId, ChatMessage message);
    List<ChatMessage> readAll(String conversationId);
    void clear(String conversationId);
}

