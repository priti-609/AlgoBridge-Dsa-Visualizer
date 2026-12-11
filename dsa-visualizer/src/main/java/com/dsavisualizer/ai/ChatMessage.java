package com.dsavisualizer.ai;

/** One turn of a conversation with Gemini. */
public record ChatMessage(Role role, String text) {

    public enum Role {
        USER("user"),
        MODEL("model");

        private final String apiName;

        Role(String apiName) {
            this.apiName = apiName;
        }

        /** The role name the Gemini REST API expects. */
        public String apiName() {
            return apiName;
        }
    }

    public static ChatMessage user(String text) {
        return new ChatMessage(Role.USER, text);
    }

    public static ChatMessage model(String text) {
        return new ChatMessage(Role.MODEL, text);
    }
}
