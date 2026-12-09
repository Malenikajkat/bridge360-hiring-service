package ru.bridge360.module;

import ru.bridge360.api.AnalyticsHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.VacancyRepository;
import ru.bridge360.service.AnalyticsService;

public final class AnalyticsModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        VacancyRepository vacancyRepository = new VacancyRepository(context.dataSource());
        ApplicationRepository applicationRepository = new ApplicationRepository(context.dataSource());
        AnalyticsService service = new AnalyticsService(vacancyRepository, applicationRepository);
        AnalyticsHandler handler = new AnalyticsHandler(service);

        router.add("GET", "/api/analytics", handler::summary);
        router.add("GET", "/api/analytics/per-vacancy", handler::perVacancy);
    }
}
