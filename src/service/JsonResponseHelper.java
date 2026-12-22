package service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

final class JsonResponseHelper {
    private JsonResponseHelper() {
    }

    static JsonObject parseAndEnsureSuccess(String responseBody) throws Exception {
        JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
        boolean success = json.has("success") && !json.get("success").isJsonNull()
                && json.get("success").getAsBoolean();
        if (!success) {
            String message = json.has("message") && !json.get("message").isJsonNull()
                    ? json.get("message").getAsString()
                    : "Permintaan ke server API gagal.";
            throw new IllegalStateException(message);
        }
        return json;
    }

    static JsonArray getDataArray(String responseBody) throws Exception {
        JsonObject json = parseAndEnsureSuccess(responseBody);
        if (!json.has("data") || !json.get("data").isJsonArray()) {
            return new JsonArray();
        }
        return json.getAsJsonArray("data");
    }

    static String getStringOrDefault(JsonObject obj, String key, String defaultValue) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            return defaultValue;
        }
        return obj.get(key).getAsString();
    }

    static int getIntOrDefault(JsonObject obj, String key, int defaultValue) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            return defaultValue;
        }
        JsonElement element = obj.get(key);
        return element.isJsonPrimitive() ? element.getAsInt() : defaultValue;
    }
}
