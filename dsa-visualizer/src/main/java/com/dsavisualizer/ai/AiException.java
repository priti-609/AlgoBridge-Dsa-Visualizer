package com.dsavisualizer.ai;

/**
 * Every way an AI request can fail, with a message that is safe and friendly to show to the user.
 * The message never contains the API key.
 */
public final class AiException extends Exception {

    /** What went wrong. The UI uses this to decide how to present the problem. */
    public enum Kind {
        /** No API key was found in the environment. */
        MISSING_KEY,
        /** Google rejected the key. */
        INVALID_KEY,
        /** Too many requests, or the free quota is used up. */
        RATE_LIMIT,
        /** The computer is offline or Google could not be reached. */
        NETWORK,
        /** Google did not answer in time. */
        TIMEOUT,
        /** The question or the answer was blocked by Gemini's safety filters. */
        BLOCKED,
        /** Google had a problem (HTTP 5xx). */
        SERVER,
        /** The configured model name does not exist. */
        MODEL_NOT_FOUND,
        /** Gemini answered, but not in a form the app can use. */
        BAD_RESPONSE,
        /** Google rejected the request itself. */
        BAD_REQUEST,
        /** The user's own input is not acceptable (empty, too long...). Nothing was sent. */
        INVALID_INPUT,
        /** The user pressed Cancel. */
        CANCELLED
    }

    private final Kind kind;

    public AiException(Kind kind, String userMessage) {
        super(userMessage);
        this.kind = kind;
    }

    public AiException(Kind kind, String userMessage, Throwable cause) {
        super(userMessage, cause);
        this.kind = kind;
    }

    public Kind getKind() {
        return kind;
    }
}
