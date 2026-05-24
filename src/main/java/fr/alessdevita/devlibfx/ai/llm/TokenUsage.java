package fr.alessdevita.devlibfx.ai.llm;

public class TokenUsage {
    private final Integer inputTokens;
    private final Integer outputTokens;

    public TokenUsage(Integer inputTokens, Integer outputTokens) {
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
    }

    public Integer getInputTokens() {
        return inputTokens;
    }

    public Integer getOutputTokens() {
        return outputTokens;
    }
}

