package fr.alessdevita.devlibfx.ai.assistant;

import java.util.Objects;

public class AssistantConfig {

    private final String model;
    private final String systemPrompt;

    public AssistantConfig(String model, String systemPrompt) {
        this.model = Objects.requireNonNull(model, "model");
        this.systemPrompt = systemPrompt == null ? "" : systemPrompt;
    }

    public String getModel() {
        return model;
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }
}

