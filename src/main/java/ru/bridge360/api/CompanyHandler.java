package ru.bridge360.api;

import ru.bridge360.http.Handler;
import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.db.TransactionTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public final class CompanyHandler implements Handler {

    private final DataSource dataSource;
    private final TransactionTemplate transactionTemplate;

    public CompanyHandler(DataSource dataSource, TransactionTemplate transactionTemplate) {
        this.dataSource = dataSource;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public Response handle(Request request) throws Exception {
        if ("POST".equals(request.method())) {
            return create(request);
        }
        return list();
    }

    private Response create(Request request) {
        String json = new String(request.body());
        String name = extractName(json);

        try (Connection connection = dataSource.getConnection()) {
            String sql = "INSERT INTO companies (name) VALUES (?)";
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, name);
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        long id = keys.getLong(1);
                        Map<String, Object> response = new HashMap<>();
                        response.put("id", id);
                        response.put("name", name);
                        return Response.json(201, response);
                    }
                }
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return Response.json(500, error);
        }
        return Response.json(500, Map.of("error", "Failed to create company"));
    }

    private Response list() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM companies ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {
            java.util.List<Map<String, Object>> companies = new java.util.ArrayList<>();
            while (resultSet.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", resultSet.getLong("id"));
                map.put("name", resultSet.getString("name"));
                companies.add(map);
            }
            return Response.json(200, companies);
        } catch (Exception e) {
            return Response.json(500, Map.of("error", e.getMessage()));
        }
    }

    private String extractName(String json) {
        int start = json.indexOf("\"name\"") + 7;
        int colon = json.indexOf(':', start);
        int quoteStart = json.indexOf('"', colon);
        int quoteEnd = json.indexOf('"', quoteStart + 1);
        return json.substring(quoteStart + 1, quoteEnd);
    }
}
