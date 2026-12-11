package com.dsavisualizer.ai;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GeminiConfigTest {

    private static GeminiConfig config(Map<String, String> env) {
        return GeminiConfig.from(env::get);
    }

    @Test
    void readsTheKeyFromTheEnvironment() {
        GeminiConfig config = config(Map.of("GEMINI_API_KEY", "abc123"));
        assertTrue(config.isConfigured());
        assertEquals("abc123", config.apiKey());
        assertEquals(GeminiConfig.DEFAULT_MODEL, config.model());
    }

    @Test
    void missingOrBlankKeyMeansNotConfigured() {
        assertFalse(config(Map.of()).isConfigured());
        assertFalse(config(Map.of("GEMINI_API_KEY", "   ")).isConfigured());
    }

    @Test
    void googleApiKeyIsAnAlias_butGeminiKeyWins() {
        assertEquals("alias", config(Map.of("GOOGLE_API_KEY", "alias")).apiKey());
        assertEquals("main", config(Map.of("GEMINI_API_KEY", "main", "GOOGLE_API_KEY", "alias")).apiKey());
    }

    @Test
    void removesSpacesAndQuotesPastedFromAnEnvFile() {
        assertEquals("abc", config(Map.of("GEMINI_API_KEY", "  \"abc\"  ")).apiKey());
        assertEquals("abc", config(Map.of("GEMINI_API_KEY", "'abc'")).apiKey());
    }

    @Test
    void modelCanBeOverridden_andIsSanitized() {
        assertEquals("gemini-x.y-lite", config(Map.of("GEMINI_API_KEY", "k", "GEMINI_MODEL", "gemini-x.y-lite")).model());
        assertEquals("gemini-x", config(Map.of("GEMINI_API_KEY", "k", "GEMINI_MODEL", "models/gemini-x")).model());
        // anything that could change the request URL falls back to the default
        assertEquals(GeminiConfig.DEFAULT_MODEL, config(Map.of("GEMINI_API_KEY", "k", "GEMINI_MODEL", "x/../../evil?a=b")).model());
        assertEquals(GeminiConfig.DEFAULT_MODEL, config(Map.of("GEMINI_API_KEY", "k", "GEMINI_MODEL", "  ")).model());
    }

    @Test
    void toStringNeverShowsTheKey() {
        String text = config(Map.of("GEMINI_API_KEY", "super-secret-key")).toString();
        assertFalse(text.contains("super-secret-key"));
        assertTrue(text.contains("set"));
    }
}
