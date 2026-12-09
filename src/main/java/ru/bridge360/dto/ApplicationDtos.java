package ru.bridge360.dto;

import ru.bridge360.domain.Application;
import ru.bridge360.domain.ApplicationHistory;

import java.time.Instant;
import java.util.List;

public final class ApplicationDtos {

    private ApplicationDtos() {
    }

    public record CreateApplicationRequest(
            long vacancyId,
            long candidateId) {
    }

    public record ApplicationResponse(
            long id,
            long vacancyId,
            long candidateId,
            String status) {

        public static ApplicationResponse from(Application app) {
            return new ApplicationResponse(
                    app.id(),
                    app.vacancyId(),
                    app.candidateId(),
                    app.status().dbValue());
        }
    }

    public record DecisionRequest(
            String reason) {
    }

    public record ApplicationDetailResponse(
            long id,
            long vacancyId,
            long candidateId,
            String candidateName,
            String candidateSpecialization,
            int candidateExperienceYears,
            java.math.BigDecimal candidateSalaryExpectation,
            String vacancyTitle,
            String status) {
    }

    public record HistoryEntry(
            long id,
            long applicationId,
            String fromStatus,
            String toStatus,
            String role,
            String reason,
            Instant createdAt) {

        public static HistoryEntry from(ApplicationHistory h) {
            return new HistoryEntry(
                    h.id(),
                    h.applicationId(),
                    h.fromStatus(),
                    h.toStatus(),
                    h.role(),
                    h.reason(),
                    h.createdAt());
        }
    }

    public record HistoryResponse(List<HistoryEntry> history) {
    }
}
