package fr.alessdevita.devlibfx.ai.llm;

public interface LlmClient {
    LlmResponse chat(LlmRequest request) throws Exception;
}

