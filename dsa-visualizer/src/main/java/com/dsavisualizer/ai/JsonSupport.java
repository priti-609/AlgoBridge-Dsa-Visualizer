package com.dsavisualizer.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;

/**
 * Forgiving JSON reading for model output. Even with JSON mode on, a model can wrap the object in a code fence,
 * leave a field out or return a single string where a list was asked for. These helpers absorb that.
 */
final class JsonSupport {

    private JsonSupport() {
    }

    /** Finds and parses the JSON object inside the text (ignoring a ```json fence or surrounding words). */
    static JsonObject parseObject(String text) throws AiException {
        if (text == null || text.isBlank()) {
            throw new AiException(AiException.Kind.BAD_RESPONSE, "Gemini sent an empty answer. Please try again.");
        }
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new AiException(AiException.Kind.BAD_RESPONSE,
                    "Gemini's answer was not in the expected format. Please try again.");
        }
        try {
            JsonElement element = JsonParser.parseString(text.substring(start, end + 1));
            if (!element.isJsonObject()) {
                throw new AiException(AiException.Kind.BAD_RESPONSE, "Gemini's answer was not in the expected format. Please try again.");
            }
            return element.getAsJsonObject();
        } catch (RuntimeException ex) {   // JsonParseException and friends
            throw new AiException(AiException.Kind.BAD_RESPONSE,
                    "Gemini's answer was cut off or malformed. Please try again.", ex);
        }
    }

    /** A text field, or "" when missing or null. Numbers and booleans are turned into text. */
    static String text(JsonObject object, String key) {
        JsonElement element = object == null ? null : object.get(key);
        if (element == null || element.isJsonNull()) {
            return "";
        }
        if (element.isJsonPrimitive()) {
            return element.getAsString().trim();
        }
        if (element.isJsonArray()) {
            return String.join("\n", texts(object, key));
        }
        return element.toString();
    }

    /** A list of texts. A single string becomes a one-item list; blank items are dropped. */
    static List<String> texts(JsonObject object, String key) {
        List<String> result = new ArrayList<>();
        JsonElement element = object == null ? null : object.get(key);
        if (element == null || element.isJsonNull()) {
            return result;
        }
        if (element.isJsonArray()) {
            for (JsonElement item : element.getAsJsonArray()) {
                String value = item.isJsonPrimitive() ? item.getAsString().trim() : item.isJsonNull() ? "" : item.toString();
                if (!value.isBlank()) {
                    result.add(value);
                }
            }
        } else if (element.isJsonPrimitive() && !element.getAsString().isBlank()) {
            result.add(element.getAsString().trim());
        }
        return result;
    }

    /** The objects inside an array field; anything that is not an object is skipped. */
    static List<JsonObject> objects(JsonObject object, String key) {
        List<JsonObject> result = new ArrayList<>();
        JsonElement element = object == null ? null : object.get(key);
        if (element != null && element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            for (JsonElement item : array) {
                if (item.isJsonObject()) {
                    result.add(item.getAsJsonObject());
                }
            }
        }
        return result;
    }

    /** A nested object field, or an empty object when missing. */
    static JsonObject object(JsonObject object, String key) {
        JsonElement element = object == null ? null : object.get(key);
        return element != null && element.isJsonObject() ? element.getAsJsonObject() : new JsonObject();
    }
}
