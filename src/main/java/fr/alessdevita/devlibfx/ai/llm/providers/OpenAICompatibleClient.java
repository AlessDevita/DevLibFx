package fr.alessdevita.devlibfx.ai.llm.providers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.alessdevita.devlibfx.ai.core.ChatMessage;
import fr.alessdevita.devlibfx.ai.core.Role;
import fr.alessdevita.devlibfx.ai.llm.LlmClient;
import fr.alessdevita.devlibfx.ai.llm.LlmRequest;
import fr.alessdevita.devlibfx.ai.llm.LlmResponse;
import fr.alessdevita.devlibfx.ai.llm.TokenUsage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;

/**
 * Minimal client for "OpenAI-compatible" chat-completions endpoints.
 *
 * This is intentionally small and conservative: no streaming, no tools, no images.
 * It is meant to be a building block for apps (Jarvis-like assistants, game NPCs, etc.).
 */
public class OpenAICompatibleClient implements LlmClient {

    private final HttpClient http;
    private final Gson gson;
    private final String baseUrl;
    private final String apiKey;

    public OpenAICompatibleClient(String baseUrl, String apiKey) {
        this(HttpClient.newHttpClient(), new Gson(), baseUrl, apiKey);
    }

    public OpenAICompatibleClient(HttpClient http, Gson gson, String baseUrl, String apiKey) {
        this.http = Objects.requireNonNull(http, "http");
        this.gson = Objects.requireNonNull(gson, "gson");
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl").replaceAll("/+$", "");
        this.apiKey = Objects.requireNonNull(apiKey, "apiKey");
    }

    @Override
    public LlmResponse chat(LlmRequest request) throws Exception {
        Objects.requireNonNull(request, "request");

        JsonObject payload = new JsonObject();
        payload.addProperty("model", request.getModel());
        if (request.getTemperature() != null) {
            payload.addProperty("temperature", request.getTemperature());
        }

        JsonArray messages = new JsonArray();
        for (ChatMessage m : request.getMessages()) {
            JsonObject jm = new JsonObject();
            jm.addProperty("role", toWireRole(m.getRole()));
            jm.addProperty("content", m.getContent());
            messages.add(jm);
        }
        payload.add("messages", messages);

        String json = gson.toJson(payload);

        Duration timeout = request.getTimeout() == null ? Duration.ofSeconds(60) : request.getTimeout();

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/chat/completions"))
                .timeout(timeout)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> resp = http.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new IllegalStateException("LLM HTTP " + resp.statusCode() + ": " + resp.body());
        }

        JsonObject root = JsonParser.parseString(resp.body()).getAsJsonObject();
        String content = "";
        if (root.has("choices")) {
            JsonArray choices = root.getAsJsonArray("choices");
            if (choices.size() > 0) {
                JsonObject choice0 = choices.get(0).getAsJsonObject();
                if (choice0.has("message")) {
                    JsonObject msg = choice0.getAsJsonObject("message");
                    if (msg.has("content") && !msg.get("content").isJsonNull()) {
                        content = msg.get("content").getAsString();
                    }
                }
            }
        }

        TokenUsage usage = null;
        if (root.has("usage") && root.get("usage").isJsonObject()) {
            JsonObject u = root.getAsJsonObject("usage");
            Integer promptTokens = u.has("prompt_tokens") ? u.get("prompt_tokens").getAsInt() : null;
            Integer completionTokens = u.has("completion_tokens") ? u.get("completion_tokens").getAsInt() : null;
            usage = new TokenUsage(promptTokens, completionTokens);
        }

        return new LlmResponse(content, usage);
    }

    private static String toWireRole(Role role) {
        if (role == null) return "user";
        return switch (role) {
            case SYSTEM -> "system";
            case USER -> "user";
            case ASSISTANT -> "assistant";
            case TOOL -> "tool";
        };
    }
}
