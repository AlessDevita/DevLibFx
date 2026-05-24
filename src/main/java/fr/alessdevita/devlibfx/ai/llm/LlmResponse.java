package fr.alessdevita.devlibfx.ai.llm;

import java.util.Objects;

public class LlmResponse {

    private final String content;
    private final TokenUsage usage;

    public LlmResponse(String content, TokenUsage usage) {
        this.content = Objects.requireNonNull(content, "content");
        this.usage = usage;
    }

    public String getContent() {
        return content;
    }

    public TokenUsage getUsage() {
        return usage;
    }
}

