package com.dsavisualizer.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Set;

/**
 * Talks to the Gemini REST API (generateContent) with the JDK's own java.net.http.HttpClient.
 * The call is blocking: run it on a background thread, never on the JavaFX thread.
 * The API key travels in the x-goog-api-key header (not in the URL) and is removed from every error message.
 */
public class GeminiClient {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(60);
    private static final long RETRY_DELAY_MILLIS = 1500;
    private static final int MAX_OUTPUT_TOKENS = 8192;
    private static final Set<String> BLOCKED_FINISH_REASONS =
            Set.of("SAFETY", "PROHIBITED_CONTENT", "BLOCKLIST", "SPII", "RECITATION", "IMAGE_SAFETY");

    private final GeminiConfig config;
    private final HttpClient http;
    private final Duration requestTimeout;
    private final long retryDelayMillis;

    public GeminiClient(GeminiConfig config) {
        this(config, HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build(), REQUEST_TIMEOUT, RETRY_DELAY_MILLIS);
    }

    /** For tests: custom HTTP client, timeout and retry delay. */
    GeminiClient(GeminiConfig config, HttpClient http, Duration requestTimeout, long retryDelayMillis) {
        this.config = config;
        this.http = http;
        this.requestTimeout = requestTimeout;
        this.retryDelayMillis = retryDelayMillis;
    }

    /**
     * Sends the conversation and returns the model's text.
     *
     * @param systemInstruction rules for the model (not part of the conversation)
     * @param messages          the conversation, oldest first; the last one should be from the user
     * @param jsonMode          true = ask Gemini to answer with a JSON object only
     */
    public String generate(String systemInstruction, List<ChatMessage> messages, boolean jsonMode) throws AiException {
        if (!config.isConfigured()) {
            throw missingKey();
        }
        String body = buildRequestBody(systemInstruction, messages, jsonMode);
        HttpRequest request = HttpRequest.newBuilder(endpoint())
                .timeout(requestTimeout)
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", config.apiKey())
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = send(request);
        if (isRetryable(response.statusCode())) {
            pause();
            response = send(request);   // one more try: these errors are often momentary
        }
        if (response.statusCode() == 200) {
            return extractText(response.body());
        }
        throw errorFor(response.statusCode(), response.body());
    }

    // ---------- request ----------

    private URI endpoint() {
        return URI.create(config.baseUrl() + "/v1beta/models/" + config.model() + ":generateContent");
    }

    static String buildRequestBody(String systemInstruction, List<ChatMessage> messages, boolean jsonMode) {
        JsonObject root = new JsonObject();
        if (systemInstruction != null && !systemInstruction.isBlank()) {
            root.add("systemInstruction", content(null, systemInstruction));
        }
        JsonArray contents = new JsonArray();
        for (ChatMessage message : messages) {
            contents.add(content(message.role().apiName(), message.text()));
        }
        root.add("contents", contents);
        JsonObject generation = new JsonObject();
        generation.addProperty("temperature", jsonMode ? 0.4 : 0.6);
        generation.addProperty("maxOutputTokens", MAX_OUTPUT_TOKENS);
        if (jsonMode) {
            generation.addProperty("responseMimeType", "application/json");
        }
        root.add("generationConfig", generation);
        return root.toString();
    }

    private static JsonObject content(String role, String text) {
        JsonObject part = new JsonObject();
        part.addProperty("text", text);
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject content = new JsonObject();
        if (role != null) {
            content.addProperty("role", role);
        }
        content.add("parts", parts);
        return content;
    }

    // ---------- sending ----------

    private HttpResponse<String> send(HttpRequest request) throws AiException {
        try {
            return http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (HttpTimeoutException ex) {
            throw new AiException(AiException.Kind.TIMEOUT,
                    "Gemini took too long to answer. Please try again in a moment.", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new AiException(AiException.Kind.CANCELLED, "The request was cancelled.", ex);
        } catch (IOException ex) {
            throw new AiException(AiException.Kind.NETWORK,
                    "Could not reach Gemini. Check your internet connection (and any proxy or firewall) and try again.", ex);
        }
    }

    private static boolean isRetryable(int status) {
        return status == 429 || status == 503;
    }

    private void pause() throws AiException {
        try {
            Thread.sleep(retryDelayMillis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new AiException(AiException.Kind.CANCELLED, "The request was cancelled.", ex);
        }
    }

    // ---------- reading the answer ----------

    /** Pulls the answer text out of a generateContent response, or explains why there is none. */
    static String extractText(String responseBody) throws AiException {
        JsonObject root;
        try {
            root = JsonParser.parseString(responseBody).getAsJsonObject();
        } catch (RuntimeException ex) {
            throw new AiException(AiException.Kind.BAD_RESPONSE, "Gemini sent a reply the app could not read. Please try again.", ex);
        }
        JsonArray candidates = root.has("candidates") && root.get("candidates").isJsonArray()
                ? root.getAsJsonArray("candidates") : new JsonArray();
        if (candidates.isEmpty()) {
            String reason = JsonSupport.text(JsonSupport.object(root, "promptFeedback"), "blockReason");
            if (!reason.isEmpty()) {
                throw blocked();
            }
            throw new AiException(AiException.Kind.BAD_RESPONSE, "Gemini returned no answer. Please try again.");
        }
        JsonObject candidate = candidates.get(0).getAsJsonObject();
        String finishReason = JsonSupport.text(candidate, "finishReason");
        StringBuilder text = new StringBuilder();
        JsonObject content = JsonSupport.object(candidate, "content");
        if (content.has("parts") && content.get("parts").isJsonArray()) {
            for (JsonElement part : content.getAsJsonArray("parts")) {
                if (!part.isJsonObject()) {
                    continue;
                }
                JsonObject partObject = part.getAsJsonObject();
                boolean thought = partObject.has("thought") && partObject.get("thought").isJsonPrimitive()
                        && partObject.get("thought").getAsBoolean();
                if (!thought && partObject.has("text") && partObject.get("text").isJsonPrimitive()) {
                    text.append(partObject.get("text").getAsString());
                }
            }
        }
        if (text.toString().isBlank()) {
            if (BLOCKED_FINISH_REASONS.contains(finishReason)) {
                throw blocked();
            }
            if ("MAX_TOKENS".equals(finishReason)) {
                throw new AiException(AiException.Kind.BAD_RESPONSE,
                        "Gemini's answer was too long and got cut off. Try a shorter question.");
            }
            throw new AiException(AiException.Kind.BAD_RESPONSE, "Gemini sent an empty answer. Please try again.");
        }
        return text.toString();
    }

    private static AiException blocked() {
        return new AiException(AiException.Kind.BLOCKED,
                "Gemini's safety filter blocked this request. Try rephrasing it as a data structures or algorithms question.");
    }

    // ---------- errors ----------

    private AiException errorFor(int status, String body) {
        String detail = redact(serverMessage(body));
        String suffix = detail.isEmpty() ? "" : " (Google says: " + detail + ")";
        if (status == 400 && detail.toLowerCase().contains("api key")) {
            return invalidKey(suffix);
        }
        return switch (status) {
            case 401, 403 -> invalidKey(suffix);
            case 404 -> new AiException(AiException.Kind.MODEL_NOT_FOUND,
                    "The model \"" + config.model() + "\" was not found. Set " + GeminiConfig.MODEL_VARIABLE
                            + " to a model your key can use, or remove it to use the default.");
            case 429 -> new AiException(AiException.Kind.RATE_LIMIT,
                    "Gemini says there were too many requests, or the free quota is used up. Wait a minute and try again.");
            default -> {
                if (status >= 500) {
                    yield new AiException(AiException.Kind.SERVER,
                            "Gemini is having trouble right now (HTTP " + status + "). Please try again shortly.");
                }
                yield new AiException(AiException.Kind.BAD_REQUEST,
                        "Gemini could not process the request (HTTP " + status + ")." + suffix);
            }
        };
    }

    private static AiException invalidKey(String suffix) {
        return new AiException(AiException.Kind.INVALID_KEY,
                "Gemini did not accept your API key. Check " + GeminiConfig.KEY_VARIABLE
                        + " (it must be a valid key from Google AI Studio)." + suffix);
    }

    static AiException missingKey() {
        return new AiException(AiException.Kind.MISSING_KEY,
                "No Gemini API key found. Set the " + GeminiConfig.KEY_VARIABLE + " environment variable and restart the app.");
    }

    /** Google's error body looks like {"error": {"message": "..."}}. Returns "" when it does not. */
    private static String serverMessage(String body) {
        try {
            JsonObject error = JsonParser.parseString(body).getAsJsonObject().getAsJsonObject("error");
            String message = JsonSupport.text(error, "message");
            return message.length() > 200 ? message.substring(0, 200) + "..." : message;
        } catch (RuntimeException ex) {
            return "";
        }
    }

    /** Defence in depth: the key must never appear in a message, even if a server echoes it back. */
    private String redact(String text) {
        String key = config.apiKey();
        return key.isEmpty() ? text : text.replace(key, "[hidden]");
    }
}
