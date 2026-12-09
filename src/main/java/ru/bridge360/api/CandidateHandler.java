package ru.bridge360.api;

import ru.bridge360.common.validation.Validator;
import ru.bridge360.domain.ApplicationStatus;
import ru.bridge360.domain.Role;
import ru.bridge360.http.Handler;
import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.AccessGuard;
import ru.bridge360.service.CandidateService;
import ru.bridge360.dto.CandidateDtos;

import java.util.List;
import java.util.Optional;

public final class CandidateHandler {

    private final CandidateService candidateService;

    public CandidateHandler(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    public Response create(Request request) {
        Role role = request.context().role();
        AccessGuard.requireRecruiter(role);

        CandidateDtos.CreateCandidateRequest body = request.body(CandidateDtos.CreateCandidateRequest.class);
        CandidateDtos.CandidateResponse response = CandidateDtos.CandidateResponse.from(
                candidateService.create(body.name(), body.specialization(),
                        body.experienceYears(), body.salaryExpectation()));
        return Response.json(201, response);
    }

    public Response get(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "id");
        Role role = request.context().role();
        Long companyId = request.context().companyId();

        // Recruiter can see any candidate
        if (role == Role.RECRUITER) {
            CandidateDtos.CandidateResponse response = CandidateDtos.CandidateResponse.from(
                    candidateService.getById(id));
            return Response.json(200, response);
        }

        // Company can only see candidates proposed to their vacancies
        if (role == Role.COMPANY) {
            if (companyId == null) {
                throw new ru.bridge360.common.error.ForbiddenException("FORBIDDEN", "Company ID required");
            }
            boolean isProposed = candidateService.isProposedToCompany(id, companyId);
            if (!isProposed) {
                throw new ru.bridge360.common.error.ForbiddenException("FORBIDDEN",
                        "Candidate not proposed to your company");
            }
            CandidateDtos.CandidateResponse response = CandidateDtos.CandidateResponse.from(
                    candidateService.getById(id));
            return Response.json(200, response);
        }

        throw new ru.bridge360.common.error.ForbiddenException("FORBIDDEN", "Unknown role");
    }
}
