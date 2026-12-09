package ru.bridge360.db;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class SchemaInitializer {

    private SchemaInitializer() {
    }

    public static void initialize(DataSource dataSource) {
        run(dataSource, "db/schema.sql");
    }

    public static void seed(DataSource dataSource) {
        run(dataSource, "db/seed.sql");
    }

    private static void run(DataSource dataSource, String resource) {
        String script = read(resource);
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            for (String part : script.split(";")) {
                String sql = part.trim();
                if (!sql.isEmpty()) {
                    statement.execute(sql);
                }
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot execute " + resource, exception);
        }
    }

    private static String read(String resource) {
        try (InputStream input = SchemaInitializer.class.getClassLoader().getResourceAsStream(resource)) {
            if (input == null) {
                throw new IllegalStateException("Resource not found: " + resource);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read " + resource, exception);
        }
    }
}
