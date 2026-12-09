package ru.bridge360.support;

import com.zaxxer.hikari.HikariDataSource;
import ru.bridge360.config.AppConfig;
import ru.bridge360.db.SchemaInitializer;
import ru.bridge360.db.TransactionTemplate;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.HttpServerApp;
import ru.bridge360.http.Router;
import ru.bridge360.module.*;

import javax.sql.DataSource;
import java.io.IOException;

public final class ApiTestServer {

    private final HttpServerApp server;
    private final String baseUrl;
    private final HikariDataSource dataSource;

    private ApiTestServer(HikariDataSource dataSource, int port) throws IOException {
        this.dataSource = dataSource;
        SchemaInitializer.initialize(dataSource);
        // Create test companies for integration tests
        createTestCompanies(dataSource);
        AppContext context = new AppContext(dataSource, new TransactionTemplate(dataSource),
                new AppConfig(port, "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1", "sa", "", "*"));
        Router router = new Router("*");
        router.add("GET", "/health", request -> ru.bridge360.http.Response.json(200, java.util.Map.of("status", "ok")));
        java.util.List<ru.bridge360.module.Module> modules = java.util.List.of(
                new VacancyModule(),
                new CandidateModule(),
                new MatchingModule(),
                new ApplicationModule(),
                new RelocationModule(),
                new AnalyticsModule());
        modules.forEach(module -> module.register(router, context));
        this.server = new HttpServerApp(port, router);
        this.server.start();
        this.baseUrl = "http://localhost:" + port;
    }

    private void createTestCompanies(DataSource dataSource) {
        try (java.sql.Connection conn = dataSource.getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            stmt.execute("MERGE INTO companies (id, name) KEY(id) VALUES (1, 'Компания Альфа')");
            stmt.execute("MERGE INTO companies (id, name) KEY(id) VALUES (2, 'Компания Бета')");
        } catch (Exception e) {
            throw new RuntimeException("Failed to create test companies", e);
        }
    }

    public static ApiTestServer start() throws IOException {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=FALSE");
        ds.setUsername("sa");
        ds.setPassword("");
        ds.setMaximumPoolSize(5);
        ds.setPoolName("test-pool");
        return new ApiTestServer(ds, 18080);
    }

    public HttpClientHelper client() {
        return new HttpClientHelper(baseUrl);
    }

    public void stop() {
        server.stop();
        dataSource.close();
    }

    public String getBaseUrl() {
        return baseUrl;
    }
}
