package com.dsavisualizer.ai;

import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Where the Gemini key and model come from. The key is read ONLY from the environment
 * (GEMINI_API_KEY, or GOOGLE_API_KEY as an alias); it is never stored, logged or shown.
 */
public final class GeminiConfig {

    public static final String KEY_VARIABLE = "GEMINI_API_KEY";
    public static final String KEY_VARIABLE_ALIAS = "GOOGLE_API_KEY";
    public static final String MODEL_VARIABLE = "GEMINI_MODEL";
    public static final String DEFAULT_MODEL = "gemini-3.8-flash";
    public static final String DEFAULT_BASE_URL = "https://generativelanguage.googleapis.com";

    private static final Pattern SAFE_MODEL = Pattern.compile("[A-Za-z0-9._-]{1,80}");

    private final String apiKey;
    private final String model;
    private final String baseUrl;

    public GeminiConfig(String apiKey, String model, String baseUrl) {
        this.apiKey = clean(apiKey);
        this.model = sanitizeModel(model);
        this.baseUrl = stripTrailingSlash(baseUrl == null || baseUrl.isBlank() ? DEFAULT_BASE_URL : baseUrl.trim());
    }

    public static GeminiConfig fromEnvironment() {
        return from(System::getenv);
    }

    /** Reads the settings through the given lookup, so tests do not need real environment variables. */
    public static GeminiConfig from(Function<String, String> environment) {
        String key = clean(environment.apply(KEY_VARIABLE));
        if (key.isEmpty()) {
            key = clean(environment.apply(KEY_VARIABLE_ALIAS));
        }
        return new GeminiConfig(key, environment.apply(MODEL_VARIABLE), DEFAULT_BASE_URL);
    }

    public boolean isConfigured() {
        return !apiKey.isEmpty();
    }

    public String apiKey() {
        return apiKey;
    }

    public String model() {
        return model;
    }

    public String baseUrl() {
        return baseUrl;
    }

    /** Never prints the key. */
    @Override
    public String toString() {
        return "GeminiConfig[model=" + model + ", key=" + (isConfigured() ? "set" : "missing") + "]";
    }

    /** Trims spaces and the quotes people often paste around a key in a .env file. */
    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        String text = value.trim();
        if (text.length() >= 2 && (text.startsWith("\"") && text.endsWith("\"") || text.startsWith("'") && text.endsWith("'"))) {
            text = text.substring(1, text.length() - 1).trim();
        }
        return text;
    }

    /** Accepts "models/x" or "x"; anything odd falls back to the default so it can never alter the request URL. */
    private static String sanitizeModel(String value) {
        String text = clean(value);
        if (text.startsWith("models/")) {
            text = text.substring("models/".length());
        }
        return SAFE_MODEL.matcher(text).matches() ? text : DEFAULT_MODEL;
    }

    private static String stripTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
