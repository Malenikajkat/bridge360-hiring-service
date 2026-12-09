package ru.bridge360.http;

import com.sun.net.httpserver.HttpExchange;
import ru.bridge360.common.error.NotFoundException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Router {

    private final Map<String, List<Route>> routes = new HashMap<>();
    private final String corsOrigin;

    public Router(String corsOrigin) {
        this.corsOrigin = corsOrigin;
    }

    public void add(String method, String pattern, Handler handler) {
        routes.computeIfAbsent(method.toUpperCase(), key -> new ArrayList<>())
                .add(new Route(method.toUpperCase(), split(pattern), handler));
    }

    public void handle(HttpExchange exchange) throws IOException {
        addCors(exchange);
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }
        try {
            Request request = Request.from(exchange);
            
            // Try to serve static files first
            if (tryServeStatic(exchange, request.path())) {
                return;
            }
            
            RouteMatch match = find(request.method(), request.path());
            if (match == null) {
                throw new NotFoundException("NOT_FOUND", "Route not found: " + request.method() + " " + request.path());
            }
            request.setPathParams(match.params());
            Response response = match.route().handler().handle(request);
            write(exchange, response);
        } catch (Exception exception) {
            ErrorHandler.write(exchange, exception);
        }
    }

    private boolean tryServeStatic(HttpExchange exchange, String path) throws IOException {
        if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            String filePath;
            String contentType;
            
            if (path.isEmpty() || path.equals("index.html")) {
                filePath = "index.html";
                contentType = "text/html";
            } else if (path.startsWith("assets/")) {
                if (path.endsWith(".js")) {
                    filePath = path;
                    contentType = "application/javascript";
                } else if (path.endsWith(".css")) {
                    filePath = path;
                    contentType = "text/css";
                } else {
                    return false;
                }
            } else {
                return false;
            }
            
            try (InputStream input = Router.class.getClassLoader().getResourceAsStream("static/" + filePath)) {
                if (input != null) {
                    byte[] content = input.readAllBytes();
                    exchange.getResponseHeaders().set("Content-Type", contentType);
                    addCors(exchange);
                    exchange.sendResponseHeaders(200, content.length);
                    try (OutputStream output = exchange.getResponseBody()) {
                        output.write(content);
                    }
                    return true;
                }
            }
        }
        return false;
    }

    private RouteMatch find(String method, String path) {
        List<Route> candidates = routes.getOrDefault(method.toUpperCase(), List.of());
        String[] actual = split(path);
        for (Route route : candidates) {
            if (route.segments().length != actual.length) {
                continue;
            }
            Map<String, String> params = new HashMap<>();
            boolean matched = true;
            for (int index = 0; index < actual.length; index++) {
                String pattern = route.segments()[index];
                if (pattern.startsWith("{") && pattern.endsWith("}")) {
                    params.put(pattern.substring(1, pattern.length() - 1), actual[index]);
                } else if (!pattern.equals(actual[index])) {
                    matched = false;
                    break;
                }
            }
            if (matched) {
                return new RouteMatch(route, params);
            }
        }
        return null;
    }

    private static String[] split(String path) {
        String normalized = path == null ? "" : path.trim();
        if (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized.isEmpty() ? new String[0] : normalized.split("/");
    }

    private void write(HttpExchange exchange, Response response) throws IOException {
        if (response.contentType() != null) {
            exchange.getResponseHeaders().set("Content-Type", response.contentType());
        }
        addCors(exchange);
        if (response.status() == 204) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }
        exchange.sendResponseHeaders(response.status(), response.body().length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response.body());
        }
    }

    private void addCors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", corsOrigin);
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PATCH,DELETE,OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type,X-Role,X-Company-Id");
    }
}
