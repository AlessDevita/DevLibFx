package fr.alessdevita.devlibfx.ai.llm;

import fr.alessdevita.devlibfx.ai.core.ChatMessage;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LlmRequest {

    private final String model;
    private final List<ChatMessage> messages;
    private final Double temperature;
    private final Duration timeout;

    public LlmRequest(String model, List<ChatMessage> messages) {
        this(model, messages, null, Duration.ofSeconds(60));
    }

    public LlmRequest(String model, List<ChatMessage> messages, Double temperature, Duration timeout) {
        this.model = Objects.requireNonNull(model, "model");
        this.messages = List.copyOf(Objects.requireNonNull(messages, "messages"));
        this.temperature = temperature;
        this.timeout = Objects.requireNonNull(timeout, "timeout");
    }

    public String getModel() {
        return model;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public Double getTemperature() {
        return temperature;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public static Builder builder(String model) {
        return new Builder(model);
    }

    public static class Builder {
        private final String model;
        private final List<ChatMessage> messages = new ArrayList<>();
        private Double temperature;
        private Duration timeout = Duration.ofSeconds(60);

        public Builder(String model) {
            this.model = Objects.requireNonNull(model, "model");
        }

        public Builder add(ChatMessage message) {
            messages.add(Objects.requireNonNull(message, "message"));
            return this;
        }

        public Builder temperature(Double temperature) {
            this.temperature = temperature;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.timeout = Objects.requireNonNull(timeout, "timeout");
            return this;
        }

        public LlmRequest build() {
            return new LlmRequest(model, messages, temperature, timeout);
        }
    }
}

