package ru.bridge360.api;

import ru.bridge360.domain.Role;
import ru.bridge360.http.Handler;
import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.AccessGuard;
import ru.bridge360.service.VacancyService;
import ru.bridge360.dto.VacancyDtos;

import java.util.List;

public final class VacancyHandler {

    private final VacancyService vacancyService;

    public VacancyHandler(VacancyService vacancyService) {
        this.vacancyService = vacancyService;
    }

    public Response create(Request request) {
        Role role = request.context().role();
        AccessGuard.requireCompany(role);
        Long companyId = request.context().companyId();

        VacancyDtos.CreateVacancyRequest body = request.body(VacancyDtos.CreateVacancyRequest.class);
        VacancyDtos.VacancyResponse response = VacancyDtos.VacancyResponse.from(
                vacancyService.create(companyId, body.title(), body.specialization(),
                        body.minExperienceYears(), body.salaryBudgetMax()));
        return Response.json(201, response);
    }

    public Response list(Request request) {
        Role role = request.context().role();
        if (role == Role.COMPANY) {
            Long companyId = request.context().companyId();
            List<VacancyDtos.VacancyResponse> responses = vacancyService.findByCompanyId(companyId).stream()
                    .map(VacancyDtos.VacancyResponse::from)
                    .toList();
            return Response.json(200, responses);
        }
        List<VacancyDtos.VacancyResponse> responses = vacancyService.findAll().stream()
                .map(VacancyDtos.VacancyResponse::from)
                .toList();
        return Response.json(200, responses);
    }

    public Response get(Request request) {
        long id = Long.parseLong(request.pathParam("id"));
        VacancyDtos.VacancyResponse response = VacancyDtos.VacancyResponse.from(vacancyService.getById(id));
        return Response.json(200, response);
    }

    public Response close(Request request) {
        long id = Long.parseLong(request.pathParam("id"));
        Role role = request.context().role();
        AccessGuard.requireRecruiter(role);
        vacancyService.close(id);
        return Response.json(200, VacancyDtos.VacancyResponse.from(vacancyService.getById(id)));
    }
}
