package ru.bridge360.config;

import java.io.InputStream;
import java.util.Properties;

public record AppConfig(int port, String dbUrl, String dbUser, String dbPassword, String corsOrigin) {

    private static final String DEFAULT_DB_URL = "jdbc:h2:file:./data/bridge360;AUTO_SERVER=TRUE";

    public static AppConfig load() {
        Properties properties = new Properties();
        try (InputStream input = AppConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot load config.properties", exception);
        }
        int port = Integer.parseInt(env("SERVER_PORT", properties.getProperty("server.port", "8080")));
        String dbUrl = env("DB_URL", properties.getProperty("db.url", DEFAULT_DB_URL));
        String dbUser = env("DB_USER", properties.getProperty("db.user", "sa"));
        String dbPassword = env("DB_PASSWORD", properties.getProperty("db.password", ""));
        String corsOrigin = env("CORS_ORIGIN", properties.getProperty("cors.origin", "*"));
        return new AppConfig(port, dbUrl, dbUser, dbPassword, corsOrigin);
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
