package fr.alessdevita.devlibfx.ai.assistant;

import fr.alessdevita.devlibfx.ai.core.ChatMessage;
import fr.alessdevita.devlibfx.ai.core.MemoryStore;
import fr.alessdevita.devlibfx.ai.core.Role;
import fr.alessdevita.devlibfx.ai.llm.LlmClient;
import fr.alessdevita.devlibfx.ai.llm.LlmRequest;
import fr.alessdevita.devlibfx.ai.llm.LlmResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Minimal "Jarvis-like" assistant core:
 * - stores the conversation in a MemoryStore
 * - sends transcript to an LLM client
 * - returns assistant text
 *
 * Tools / voice / UI wiring are intentionally out of scope here.
 */
public class Assistant {

    private final AssistantConfig config;
    private final LlmClient llm;
    private final MemoryStore memory;

    public Assistant(AssistantConfig config, LlmClient llm, MemoryStore memory) {
        this.config = Objects.requireNonNull(config, "config");
        this.llm = Objects.requireNonNull(llm, "llm");
        this.memory = Objects.requireNonNull(memory, "memory");
    }

    public String respond(String conversationId, String userMessage) throws Exception {
        Objects.requireNonNull(conversationId, "conversationId");
        Objects.requireNonNull(userMessage, "userMessage");

        memory.append(conversationId, new ChatMessage(Role.USER, userMessage));

        List<ChatMessage> transcript = new ArrayList<>();
        if (!config.getSystemPrompt().isBlank()) {
            transcript.add(new ChatMessage(Role.SYSTEM, config.getSystemPrompt()));
        }
        transcript.addAll(memory.readAll(conversationId));

        LlmRequest.Builder builder = LlmRequest.builder(config.getModel())
                .timeout(java.time.Duration.ofSeconds(60));
        for (ChatMessage m : transcript) {
            builder.add(m);
        }
        LlmRequest req = builder.build();

        LlmResponse resp = llm.chat(req);
        String answer = resp.getContent() == null ? "" : resp.getContent();

        memory.append(conversationId, new ChatMessage(Role.ASSISTANT, answer));
        return answer;
    }
}
