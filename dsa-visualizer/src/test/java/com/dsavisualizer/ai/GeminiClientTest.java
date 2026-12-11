package com.dsavisualizer.ai;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/** Runs the real GeminiClient against a tiny local HTTP server that plays the part of Gemini. */
class GeminiClientTest {

    private static final String KEY = "TEST-KEY-12345";

    /** What the fake server saw. */
    private final List<String> paths = Collections.synchronizedList(new ArrayList<>());
    private final List<String> keyHeaders = Collections.synchronizedList(new ArrayList<>());
    private final List<String> bodies = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger calls = new AtomicInteger();
    private HttpServer server;

    @AfterEach
    void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    /** Starts a server whose n-th answer is replies[min(n, last)] as {status, body}. */
    private GeminiClient clientReplying(String key, long timeoutMillis, Object[]... replies) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            int n = calls.getAndIncrement();
            paths.add(exchange.getRequestURI().toString());
            keyHeaders.add(String.valueOf(exchange.getRequestHeaders().getFirst("x-goog-api-key")));
            bodies.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            Object[] reply = replies[Math.min(n, replies.length - 1)];
            if (reply.length > 2) {
                try {
                    Thread.sleep((Integer) reply[2]);
                } catch (InterruptedException ignored) {
                    // client gave up
                }
            }
            byte[] bytes = ((String) reply[1]).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            try {
                exchange.sendResponseHeaders((Integer) reply[0], bytes.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(bytes);
                }
            } catch (IOException ignored) {
                // client already disconnected (timeout test)
            }
        });
        server.start();
        GeminiConfig config = new GeminiConfig(key, "test-model", "http://127.0.0.1:" + server.getAddress().getPort());
        return new GeminiClient(config, HttpClient.newHttpClient(), Duration.ofMillis(timeoutMillis), 10);
    }

    private static Object[] reply(int status, String body) {
        return new Object[] {status, body};
    }

    private static String answer(String text) {
        return "{\"candidates\":[{\"content\":{\"role\":\"model\",\"parts\":[{\"text\":" + quote(text)
                + "}]},\"finishReason\":\"STOP\"}]}";
    }

    private static String quote(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }

    private static AiException failure(GeminiClient client) {
        return assertThrows(AiException.class, () -> client.generate("rules", List.of(ChatMessage.user("hi")), false));
    }

    // ---------- success ----------

    @Test
    void sendsTheKeyInAHeader_neverInTheUrl_andReturnsTheText() throws Exception {
        GeminiClient client = clientReplying(KEY, 5000, reply(200, answer("Hello there")));
        String text = client.generate("be kind", List.of(ChatMessage.user("hi")), false);

        assertEquals("Hello there", text);
        assertEquals("/v1beta/models/test-model:generateContent", paths.get(0));
        assertEquals(KEY, keyHeaders.get(0));
        assertFalse(paths.get(0).contains(KEY));
    }

    @Test
    void requestBodyHasSystemInstructionRolesAndJsonMode() throws Exception {
        GeminiClient client = clientReplying(KEY, 5000, reply(200, answer("{}")));
        client.generate("SYS-RULES", List.of(ChatMessage.user("q1"), ChatMessage.model("a1"), ChatMessage.user("q2")), true);

        String body = bodies.get(0);
        assertTrue(body.contains("\"systemInstruction\""));
        assertTrue(body.contains("SYS-RULES"));
        assertTrue(body.contains("\"role\":\"user\""));
        assertTrue(body.contains("\"role\":\"model\""));
        assertTrue(body.contains("\"responseMimeType\":\"application/json\""));
        assertFalse(body.contains(KEY));
    }

    @Test
    void plainModeDoesNotAskForJson() throws Exception {
        GeminiClient client = clientReplying(KEY, 5000, reply(200, answer("ok")));
        client.generate("rules", List.of(ChatMessage.user("hi")), false);
        assertFalse(bodies.get(0).contains("responseMimeType"));
    }

    @Test
    void joinsAllTextPartsAndSkipsThoughtParts() throws Exception {
        String body = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"secret thinking\",\"thought\":true},"
                + "{\"text\":\"Part one. \"},{\"text\":\"Part two.\"}]},\"finishReason\":\"STOP\"}]}";
        GeminiClient client = clientReplying(KEY, 5000, reply(200, body));
        assertEquals("Part one. Part two.", client.generate("r", List.of(ChatMessage.user("hi")), false));
    }

    // ---------- retry ----------

    @Test
    void retriesOnceAfterATemporaryError() throws Exception {
        GeminiClient client = clientReplying(KEY, 5000, reply(503, "{\"error\":{\"message\":\"overloaded\"}}"),
                reply(200, answer("second time lucky")));
        assertEquals("second time lucky", client.generate("r", List.of(ChatMessage.user("hi")), false));
        assertEquals(2, calls.get());
    }

    @Test
    void doesNotRetryForeverOnRateLimit() throws Exception {
        GeminiClient client = clientReplying(KEY, 5000, reply(429, "{\"error\":{\"message\":\"quota\"}}"));
        AiException ex = failure(client);
        assertEquals(AiException.Kind.RATE_LIMIT, ex.getKind());
        assertEquals(2, calls.get());
    }

    // ---------- error mapping ----------

    @Test
    void badKeyIsReportedAsInvalidKey_andTheKeyIsNeverRepeated() throws Exception {
        String echo = "{\"error\":{\"code\":400,\"message\":\"API key not valid: " + KEY + ". Please pass a valid API key.\"}}";
        AiException ex = failure(clientReplying(KEY, 5000, reply(400, echo)));
        assertEquals(AiException.Kind.INVALID_KEY, ex.getKind());
        assertFalse(ex.getMessage().contains(KEY));
        assertTrue(ex.getMessage().contains("GEMINI_API_KEY"));
    }

    @Test
    void forbiddenIsInvalidKey() throws Exception {
        assertEquals(AiException.Kind.INVALID_KEY,
                failure(clientReplying(KEY, 5000, reply(403, "{\"error\":{\"message\":\"denied\"}}"))).getKind());
    }

    @Test
    void unknownModelIsReported() throws Exception {
        AiException ex = failure(clientReplying(KEY, 5000, reply(404, "{\"error\":{\"message\":\"not found\"}}")));
        assertEquals(AiException.Kind.MODEL_NOT_FOUND, ex.getKind());
        assertTrue(ex.getMessage().contains("test-model"));
    }

    @Test
    void serverErrorsAreReported() throws Exception {
        assertEquals(AiException.Kind.SERVER, failure(clientReplying(KEY, 5000, reply(500, "oops"))).getKind());
    }

    @Test
    void otherClientErrorsKeepTheServerMessage() throws Exception {
        AiException ex = failure(clientReplying(KEY, 5000, reply(400, "{\"error\":{\"message\":\"Unsupported field\"}}")));
        assertEquals(AiException.Kind.BAD_REQUEST, ex.getKind());
        assertTrue(ex.getMessage().contains("Unsupported field"));
    }

    @Test
    void aBlockedPromptIsReported() throws Exception {
        String body = "{\"promptFeedback\":{\"blockReason\":\"SAFETY\"}}";
        assertEquals(AiException.Kind.BLOCKED, failure(clientReplying(KEY, 5000, reply(200, body))).getKind());
    }

    @Test
    void aBlockedAnswerIsReported() throws Exception {
        String body = "{\"candidates\":[{\"finishReason\":\"SAFETY\"}]}";
        assertEquals(AiException.Kind.BLOCKED, failure(clientReplying(KEY, 5000, reply(200, body))).getKind());
    }

    @Test
    void emptyOrBrokenAnswersAreBadResponses() throws Exception {
        assertEquals(AiException.Kind.BAD_RESPONSE,
                failure(clientReplying(KEY, 5000, reply(200, "{\"candidates\":[]}"))).getKind());
        server.stop(0);
        assertEquals(AiException.Kind.BAD_RESPONSE,
                failure(clientReplying(KEY, 5000, reply(200, "this is not json"))).getKind());
    }

    @Test
    void truncatedAnswerWithoutTextIsExplained() throws Exception {
        String body = "{\"candidates\":[{\"content\":{\"parts\":[]},\"finishReason\":\"MAX_TOKENS\"}]}";
        AiException ex = failure(clientReplying(KEY, 5000, reply(200, body)));
        assertEquals(AiException.Kind.BAD_RESPONSE, ex.getKind());
        assertTrue(ex.getMessage().contains("too long"));
    }

    // ---------- network problems ----------

    @Test
    void slowServerIsATimeout() throws Exception {
        GeminiClient client = clientReplying(KEY, 300, new Object[] {200, answer("late"), 2000});
        assertEquals(AiException.Kind.TIMEOUT, failure(client).getKind());
    }

    @Test
    void unreachableServerIsANetworkError() {
        GeminiConfig config = new GeminiConfig(KEY, "test-model", "http://127.0.0.1:1");   // nothing listens on port 1
        GeminiClient client = new GeminiClient(config, HttpClient.newHttpClient(), Duration.ofSeconds(2), 10);
        AiException ex = failure(client);
        assertEquals(AiException.Kind.NETWORK, ex.getKind());
        assertFalse(ex.getMessage().contains(KEY));
    }

    @Test
    void withoutAKeyNothingIsSent() throws Exception {
        GeminiClient client = clientReplying("", 5000, reply(200, answer("never")));
        assertEquals(AiException.Kind.MISSING_KEY, failure(client).getKind());
        assertEquals(0, calls.get());
    }

    @Test
    void interruptedRequestIsReportedAsCancelled() throws Exception {
        GeminiClient client = clientReplying(KEY, 10_000, new Object[] {200, answer("late"), 3000});
        AiException[] caught = new AiException[1];
        Thread worker = new Thread(() -> caught[0] = failure(client));
        worker.start();
        Thread.sleep(300);
        worker.interrupt();
        worker.join(5000);
        assertNotNull(caught[0]);
        assertEquals(AiException.Kind.CANCELLED, caught[0].getKind());
    }
}
