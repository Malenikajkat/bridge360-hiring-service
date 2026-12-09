package ru.bridge360;

import com.zaxxer.hikari.HikariDataSource;
import ru.bridge360.config.AppConfig;
import ru.bridge360.config.DataSourceFactory;
import ru.bridge360.db.SchemaInitializer;
import ru.bridge360.db.TransactionTemplate;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.HttpServerApp;
import ru.bridge360.http.Response;
import ru.bridge360.http.Router;
import ru.bridge360.module.AnalyticsModule;
import ru.bridge360.module.ApplicationModule;
import ru.bridge360.module.CandidateModule;
import ru.bridge360.module.CompanyModule;
import ru.bridge360.module.MatchingModule;
import ru.bridge360.module.Module;
import ru.bridge360.module.RelocationModule;
import ru.bridge360.module.VacancyModule;

import java.util.List;
import java.util.Map;

public final class App {

    private App() {
    }

    public static void main(String[] args) throws Exception {
        AppConfig config = AppConfig.load();
        HikariDataSource dataSource = DataSourceFactory.create(config);
        try {
            SchemaInitializer.initialize(dataSource);
            SchemaInitializer.seed(dataSource);
            AppContext context = new AppContext(dataSource, new TransactionTemplate(dataSource), config);
            Router router = new Router(config.corsOrigin());
            router.add("GET", "/health", request -> Response.json(200, Map.of("status", "ok")));

            List<Module> modules = List.of(
                    new CompanyModule(),
                    new VacancyModule(),
                    new CandidateModule(),
                    new MatchingModule(),
                    new ApplicationModule(),
                    new RelocationModule(),
                    new AnalyticsModule());
            modules.forEach(module -> module.register(router, context));

            HttpServerApp server = new HttpServerApp(config.port(), router);
            server.start();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                server.stop();
                dataSource.close();
            }));

            System.out.println("Bridge360 started on http://localhost:" + server.port());
            Thread.currentThread().join();
        } catch (Exception exception) {
            dataSource.close();
            throw exception;
        }
    }
}
