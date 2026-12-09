package ru.bridge360.module;

import ru.bridge360.api.MatchingHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.CandidateRepository;
import ru.bridge360.repository.VacancyRepository;
import ru.bridge360.service.MatchingService;

public final class MatchingModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        CandidateRepository candidateRepository = new CandidateRepository(context.dataSource());
        VacancyRepository vacancyRepository = new VacancyRepository(context.dataSource());
        ApplicationRepository applicationRepository = new ApplicationRepository(context.dataSource());
        MatchingService service = new MatchingService(candidateRepository, vacancyRepository, applicationRepository);
        MatchingHandler handler = new MatchingHandler(service);

        router.add("GET", "/api/vacancies/{id}/matching", handler::match);
    }
}
