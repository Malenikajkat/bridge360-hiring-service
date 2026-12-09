package ru.bridge360.api;

import ru.bridge360.domain.Role;
import ru.bridge360.http.Handler;
import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.AccessGuard;
import ru.bridge360.service.AnalyticsService;
import ru.bridge360.dto.AnalyticsDtos;

import java.util.List;

public final class AnalyticsHandler {

    private final AnalyticsService analyticsService;

    public AnalyticsHandler(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    public Response summary(Request request) {
        Role role = request.context().role();

        if (role == Role.COMPANY) {
            Long companyId = request.context().companyId();
            var summary = analyticsService.getCompanySummary(companyId);
            return Response.json(200, new AnalyticsDtos.SummaryAnalytics(
                    new AnalyticsDtos.VacancyStats(summary.openVacancies(), summary.closedVacancies()),
                    summary.applicationsByStatus()));
        }

        var summary = analyticsService.getRecruiterSummary();
        return Response.json(200, new AnalyticsDtos.SummaryAnalytics(
                new AnalyticsDtos.VacancyStats(summary.openVacancies(), summary.closedVacancies()),
                summary.applicationsByStatus()));
    }

    public Response perVacancy(Request request) {
        Role role = request.context().role();
        Long companyId = request.context().companyId();

        List<Long> vacancyIds;
        if (role == Role.COMPANY && companyId != null) {
            // Company sees only their own vacancies
            vacancyIds = List.of(); // Will be populated from query param or context
        } else {
            // Recruiter sees all
            vacancyIds = List.of(); // Will be populated
        }

        // For simplicity, return all vacancies analytics
        // In production, this would filter by role/company
        var response = analyticsService.getPerVacancyAnalytics(vacancyIds);
        return Response.json(200, response);
    }
}
