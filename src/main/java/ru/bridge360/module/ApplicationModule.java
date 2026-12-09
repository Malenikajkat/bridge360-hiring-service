package ru.bridge360.module;

import ru.bridge360.api.ApplicationHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.*;
import ru.bridge360.service.ApplicationService;

public final class ApplicationModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        ApplicationRepository applicationRepository = new ApplicationRepository(context.dataSource());
        VacancyRepository vacancyRepository = new VacancyRepository(context.dataSource());
        CandidateRepository candidateRepository = new CandidateRepository(context.dataSource());
        HistoryRepository historyRepository = new HistoryRepository(context.dataSource());
        RelocationRepository relocationRepository = new RelocationRepository(context.dataSource());
        ApplicationService service = new ApplicationService(
                applicationRepository, vacancyRepository, candidateRepository,
                historyRepository, relocationRepository, context.transactionTemplate());
        ApplicationHandler handler = new ApplicationHandler(service);

        router.add("POST", "/api/applications", handler::create);
        router.add("GET", "/api/applications/{id}", handler::get);
        router.add("GET", "/api/applications/{id}/history", handler::history);
        router.add("POST", "/api/applications/{id}/decision", handler::decision);
        router.add("POST", "/api/applications/{id}/offer-confirm", handler::offerConfirm);
        router.add("POST", "/api/applications/{id}/started", handler::markStarted);
        router.add("GET", "/api/vacancies/{vacancyId}/applications", handler::list);
        router.add("GET", "/api/candidates/{candidateId}/applications", handler::listByCandidate);
        router.add("GET", "/api/vacancies/{vacancyId}/export-csv", handler::exportCsv);
    }
}
