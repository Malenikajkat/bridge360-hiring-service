package ru.bridge360.dto;

import java.util.List;
import java.util.Map;

public final class AnalyticsDtos {

    private AnalyticsDtos() {
    }

    public record SummaryAnalytics(
            VacancyStats vacancies,
            Map<String, Integer> applicationsByStatus) {
    }

    public record VacancyStats(
            int open,
            int closed) {
    }

    public record PerVacancyAnalytics(
            long vacancyId,
            String vacancyTitle,
            int totalProposals,
            Map<String, Integer> statusBreakdown) {
    }

    public record PerVacancyListResponse(List<PerVacancyAnalytics> analytics) {
    }
}
