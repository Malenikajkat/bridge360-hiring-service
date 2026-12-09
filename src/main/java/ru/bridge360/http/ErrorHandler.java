package ru.bridge360.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sun.net.httpserver.HttpExchange;
import ru.bridge360.common.error.ApiException;
import ru.bridge360.common.error.ErrorResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class ErrorHandler {

    private ErrorHandler() {
    }

    public static void write(HttpExchange exchange, Exception exception) throws IOException {
        int status;
        String code;
        String message;
        Object details = null;

        if (exception instanceof ApiException apiException) {
            status = apiException.status();
            code = apiException.code();
            message = apiException.getMessage();
        } else if (exception instanceof JsonProcessingException) {
            status = 400;
            code = "INVALID_JSON";
            message = "Invalid JSON body";
        } else {
            status = 500;
            code = "INTERNAL_ERROR";
            message = "Internal server error";
            exception.printStackTrace();
        }

        byte[] body = Json.write(new ErrorResponse(code, message, details)).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
