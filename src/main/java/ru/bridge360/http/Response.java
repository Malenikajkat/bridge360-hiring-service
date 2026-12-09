package ru.bridge360.http;

import java.nio.charset.StandardCharsets;

public record Response(int status, String contentType, byte[] body) {

    public static Response json(int status, Object value) {
        return new Response(status, "application/json", Json.write(value).getBytes(StandardCharsets.UTF_8));
    }

    public static Response text(int status, String value, String contentType) {
        return new Response(status, contentType, value.getBytes(StandardCharsets.UTF_8));
    }

    public static Response noContent() {
        return new Response(204, null, new byte[0]);
    }
}
