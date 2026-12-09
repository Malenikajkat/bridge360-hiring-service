package ru.bridge360.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

public final class HttpClientHelper {

    private final String baseUrl;
    private final ObjectMapper mapper = new ObjectMapper();

    public HttpClientHelper(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String get(String path, String role, Long companyId) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .header("X-Role", role)
                .header("X-Company-Id", companyId != null ? companyId.toString() : "1")
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    public String post(String path, Object body, String role, Long companyId) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        String json;
        if (body instanceof String str) {
            json = str;
        } else {
            json = mapper.writeValueAsString(body);
        }
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .header("X-Role", role)
                .header("X-Company-Id", companyId != null ? companyId.toString() : "1")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    public int postStatus(String path, Object body, String role, Long companyId) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        String json;
        if (body instanceof String str) {
            json = str;
        } else {
            json = mapper.writeValueAsString(body);
        }
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .header("X-Role", role)
                .header("X-Company-Id", companyId != null ? companyId.toString() : "1")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.statusCode();
    }

    public String postRaw(String path, String jsonBody, String role, Long companyId) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .header("X-Role", role)
                .header("X-Company-Id", companyId != null ? companyId.toString() : "1")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    public int postRawStatus(String path, String jsonBody, String role, Long companyId) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .header("X-Role", role)
                .header("X-Company-Id", companyId != null ? companyId.toString() : "1")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.statusCode();
    }

    public long extractId(String json) {
        try {
            JsonNode node = mapper.readTree(json);
            return node.get("id").asLong();
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract id from JSON: " + json, e);
        }
    }

    public String extractStatus(String json) {
        try {
            JsonNode node = mapper.readTree(json);
            return node.get("status").asText();
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract status from JSON: " + json, e);
        }
    }
}
