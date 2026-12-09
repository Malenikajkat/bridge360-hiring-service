package ru.bridge360.module;

import ru.bridge360.api.VacancyHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.*;
import ru.bridge360.service.VacancyService;

public final class VacancyModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        VacancyRepository vacancyRepository = new VacancyRepository(context.dataSource());
        CompanyRepository companyRepository = new CompanyRepository(context.dataSource());
        ApplicationRepository applicationRepository = new ApplicationRepository(context.dataSource());
        VacancyService service = new VacancyService(
                vacancyRepository, companyRepository, applicationRepository, context.transactionTemplate());
        VacancyHandler handler = new VacancyHandler(service);

        router.add("POST", "/api/vacancies", handler::create);
        router.add("GET", "/api/vacancies", handler::list);
        router.add("GET", "/api/vacancies/{id}", handler::get);
        router.add("POST", "/api/vacancies/{id}/close", handler::close);
    }
}
