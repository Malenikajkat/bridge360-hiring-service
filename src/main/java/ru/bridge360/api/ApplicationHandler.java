package ru.bridge360.api;

import ru.bridge360.common.validation.Validator;
import ru.bridge360.domain.ApplicationStatus;
import ru.bridge360.domain.Role;
import ru.bridge360.http.Handler;
import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.AccessGuard;
import ru.bridge360.service.ApplicationService;
import ru.bridge360.dto.ApplicationDtos;

import java.util.List;

public final class ApplicationHandler {

    private final ApplicationService applicationService;

    public ApplicationHandler(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    public Response create(Request request) {
        Role role = request.context().role();
        AccessGuard.requireRecruiter(role);

        ApplicationDtos.CreateApplicationRequest body = request.body(ApplicationDtos.CreateApplicationRequest.class);
        var application = applicationService.create(body.vacancyId(), body.candidateId(), role);
        return Response.json(201, ApplicationDtos.ApplicationResponse.from(application));
    }

    public Response list(Request request) {
        long vacancyId = Validator.parseId(request.pathParam("vacancyId"), "vacancyId");
        List<ApplicationDtos.ApplicationResponse> responses = applicationService.getByVacancyId(vacancyId).stream()
                .map(ApplicationDtos.ApplicationResponse::from)
                .toList();
        return Response.json(200, responses);
    }

    public Response listByCandidate(Request request) {
        long candidateId = Validator.parseId(request.pathParam("candidateId"), "candidateId");
        List<ApplicationDtos.ApplicationResponse> responses = applicationService.getByCandidateId(candidateId).stream()
                .map(ApplicationDtos.ApplicationResponse::from)
                .toList();
        return Response.json(200, responses);
    }

    public Response get(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "id");
        var detail = applicationService.getApplicationDetail(id);
        return Response.json(200, detail);
    }

    public Response decision(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "id");
        Role role = request.context().role();
        Long companyId = request.context().companyId();
        ApplicationDtos.DecisionRequest body = request.body(ApplicationDtos.DecisionRequest.class);

        // Company role required for decision
        AccessGuard.requireCompany(role);
        if (companyId == null) {
            throw new ru.bridge360.common.error.ForbiddenException("FORBIDDEN", "Company ID required");
        }

        ApplicationStatus target;
        String reason = body.reason();
        
        // Empty or null reason means accept, non-empty means reject
        if (reason == null || reason.isBlank()) {
            target = ApplicationStatus.ACCEPTED;
        } else {
            target = ApplicationStatus.REJECTED;
        }

        var application = applicationService.transition(id, target, role, reason, companyId);
        return Response.json(200, ApplicationDtos.ApplicationResponse.from(application));
    }

    public Response offerConfirm(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "id");
        Role role = request.context().role();
        Long companyId = request.context().companyId();
        AccessGuard.requireCompany(role);
        if (companyId == null) {
            throw new ru.bridge360.common.error.ForbiddenException("FORBIDDEN", "Company ID required");
        }

        var application = applicationService.transition(id, ApplicationStatus.OFFER_CONFIRMED, role, "offer_confirmed", companyId);
        return Response.json(200, ApplicationDtos.ApplicationResponse.from(application));
    }

    public Response markStarted(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "id");
        Role role = request.context().role();
        AccessGuard.requireRecruiter(role);

        var application = applicationService.transition(id, ApplicationStatus.STARTED, role, "started", null);
        return Response.json(200, ApplicationDtos.ApplicationResponse.from(application));
    }

    public Response history(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "id");
        Role role = request.context().role();
        Long companyId = request.context().companyId();

        List<ApplicationDtos.HistoryEntry> entries;
        if (role == Role.COMPANY && companyId != null) {
            var history = applicationService.getHistory(id, companyId);
            entries = history.stream().map(ApplicationDtos.HistoryEntry::from).toList();
        } else {
            var history = applicationService.getHistory(id);
            entries = history.stream().map(ApplicationDtos.HistoryEntry::from).toList();
        }
        return Response.json(200, new ApplicationDtos.HistoryResponse(entries));
    }

    public Response exportCsv(Request request) {
        long vacancyId = Validator.parseId(request.pathParam("vacancyId"), "vacancyId");
        Role role = request.context().role();
        AccessGuard.requireRecruiter(role);

        String csv = applicationService.exportToCsv(vacancyId);
        return Response.text(200, csv, "text/csv; charset=utf-8");
    }
}
