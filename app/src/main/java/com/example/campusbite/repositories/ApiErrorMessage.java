package com.example.campusbite.repositories;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import retrofit2.Response;

public final class ApiErrorMessage {
    private ApiErrorMessage() { }

    public static String from(Response<?> response) {
        if (response.errorBody() != null) {
            try {
                JsonElement parsed = JsonParser.parseString(response.errorBody().string());
                if (parsed.isJsonObject()) {
                    JsonObject body = parsed.getAsJsonObject();
                    String detail = stringField(body, "detail");
                    if (detail != null) return detail;
                    String message = stringField(body, "message");
                    if (message != null) return message;
                    String title = stringField(body, "title");
                    if (title != null) return title;
                }
            } catch (IOException | IllegalStateException ignored) { }
        }
        return "Request failed (" + response.code() + "). Please try again.";
    }

    public static String from(Throwable error) {
        if (error instanceof SocketTimeoutException) return "The CampusBite server took too long to respond.";
        if (error instanceof UnknownHostException) return "Couldn't find the CampusBite server. Check its address and try again.";
        return "Couldn't connect to the CampusBite server. Check that it's running and try again.";
    }

    private static String stringField(JsonObject object, String field) {
        JsonElement value = object.get(field);
        if (value == null || value.isJsonNull() || !value.isJsonPrimitive()) return null;
        String text = value.getAsString();
        return text == null || text.trim().isEmpty() ? null : text;
    }
}
