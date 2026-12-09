package ru.bridge360.module;

import ru.bridge360.api.CandidateHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.CandidateRepository;
import ru.bridge360.service.CandidateService;

public final class CandidateModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        CandidateRepository candidateRepository = new CandidateRepository(context.dataSource());
        CandidateService service = new CandidateService(candidateRepository, context.transactionTemplate());
        CandidateHandler handler = new CandidateHandler(service);

        router.add("POST", "/api/candidates", handler::create);
        router.add("GET", "/api/candidates/{id}", handler::get);
    }
}
