package ru.bridge360.service;

import ru.bridge360.common.error.*;
import ru.bridge360.db.DataAccessException;
import ru.bridge360.db.TransactionTemplate;
import ru.bridge360.domain.*;
import ru.bridge360.repository.*;

import java.sql.Connection;
import java.time.Instant;
import java.util.List;

public final class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final VacancyRepository vacancyRepository;
    private final CandidateRepository candidateRepository;
    private final HistoryRepository historyRepository;
    private final RelocationRepository relocationRepository;
    private final TransactionTemplate transactionTemplate;

    public ApplicationService(ApplicationRepository applicationRepository,
                              VacancyRepository vacancyRepository,
                              CandidateRepository candidateRepository,
                              HistoryRepository historyRepository,
                              RelocationRepository relocationRepository,
                              TransactionTemplate transactionTemplate) {
        this.applicationRepository = applicationRepository;
        this.vacancyRepository = vacancyRepository;
        this.candidateRepository = candidateRepository;
        this.historyRepository = historyRepository;
        this.relocationRepository = relocationRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public Application create(long vacancyId, long candidateId, Role role) {
        AccessGuard.requireRecruiter(role);

        Vacancy vacancy = vacancyRepository.findById(vacancyId)
                .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Vacancy not found: " + vacancyId));
        AccessGuard.requireVacancyOpen(vacancy);

        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Candidate not found: " + candidateId));

        return transactionTemplate.inTransaction((Connection connection) -> {
            if (applicationRepository.existsByVacancyAndCandidate(connection, vacancyId, candidateId)) {
                throw new ConflictException("DUPLICATE_APPLICATION",
                        "This candidate is already proposed for this vacancy");
            }
            Application application = new Application(0, vacancyId, candidateId,
                    ApplicationStatus.PROPOSED, Instant.now(), Instant.now());
            return applicationRepository.insert(connection, application);
        });
    }

    public Application transition(long applicationId, ApplicationStatus target, Role role, String reason) {
        return transition(applicationId, target, role, reason, null);
    }

    public Application transition(long applicationId, ApplicationStatus target, Role role, String reason, Long companyId) {
        final String finalReason = reason;
        return transactionTemplate.inTransaction((Connection connection) -> {
            Application application = applicationRepository.findById(connection, applicationId)
                    .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Application not found: " + applicationId));

            if (!application.status().canTransitionTo(target)) {
                throw new BadRequestException("INVALID_TRANSITION",
                        "Cannot transition from " + application.status().dbValue() + " to " + target.dbValue());
            }

            // Verify company owns the vacancy if companyId is provided
            if (companyId != null) {
                Vacancy vacancy = vacancyRepository.findById(connection, application.vacancyId())
                        .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Vacancy not found"));
                AccessGuard.requireOwnVacancy(vacancy, companyId);
            }

            applicationRepository.updateStatus(connection, applicationId, target);

            // Record history
            ApplicationHistory history = new ApplicationHistory(
                    0, applicationId,
                    application.status().dbValue(),
                    target.dbValue(),
                    role.name(),
                    finalReason,
                    Instant.now());
            historyRepository.insert(connection, history);

            // If offer confirmed, create relocation checklist (idempotent)
            if (target == ApplicationStatus.OFFER_CONFIRMED) {
                createRelocationChecklist(connection, applicationId);
            }

            // Return updated application using same connection
            return applicationRepository.findById(connection, applicationId)
                    .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Application not found after update"));
        });
    }

    private void createRelocationChecklist(Connection connection, long applicationId) {
        String[] items = {"разрешение на работу", "виза", "жильё", "первичное обустройство"};
        for (String itemName : items) {
            try {
                RelocationItem item = new RelocationItem(0, applicationId, itemName, false, null);
                relocationRepository.insert(connection, item);
            } catch (java.sql.SQLException exception) {
                // Item might already exist (idempotent)
            }
        }
    }

    public Application getById(long applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Application not found: " + applicationId));
    }

    public List<Application> getByVacancyId(long vacancyId) {
        return applicationRepository.findByVacancyId(vacancyId);
    }

    public List<Application> getByCandidateId(long candidateId) {
        return applicationRepository.findByCandidateId(candidateId);
    }

    public List<ApplicationHistory> getHistory(long applicationId) {
        return historyRepository.findByApplicationId(applicationId);
    }

    public List<ApplicationHistory> getHistory(long applicationId, long companyId) {
        return transactionTemplate.inTransaction((Connection connection) -> {
            List<ApplicationHistory> allHistory = historyRepository.findByApplicationId(applicationId);
            Application application = applicationRepository.findById(connection, applicationId)
                    .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Application not found: " + applicationId));
            Vacancy vacancy = vacancyRepository.findById(connection, application.vacancyId())
                    .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Vacancy not found"));
            
            if (vacancy.companyId() == companyId) {
                return allHistory;
            }
            return List.of();
        });
    }

    public ApplicationDetailResponse getApplicationDetail(long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Application not found: " + applicationId));

        Candidate candidate = candidateRepository.findById(application.candidateId())
                .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Candidate not found"));

        Vacancy vacancy = vacancyRepository.findById(application.vacancyId())
                .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Vacancy not found"));

        return new ApplicationDetailResponse(
                application.id(),
                application.vacancyId(),
                application.candidateId(),
                candidate.name(),
                candidate.specialization(),
                candidate.experienceYears(),
                candidate.salaryExpectation(),
                vacancy.title(),
                application.status().dbValue());
    }

    public boolean vacancyHasStartedApplication(long vacancyId) {
        List<Application> applications = applicationRepository.findByVacancyId(vacancyId);
        return applications.stream()
                .anyMatch(a -> a.status() == ApplicationStatus.STARTED);
    }

    public String exportToCsv(long vacancyId) {
        List<Application> applications = applicationRepository.findByVacancyId(vacancyId);
        StringBuilder csv = new StringBuilder();
        csv.append("application_id,candidate_name,candidate_specialization,status\n");
        
        for (Application app : applications) {
            Candidate candidate = candidateRepository.findById(app.candidateId())
                    .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Candidate not found: " + app.candidateId()));
            
            String candidateName = escapeCsv(candidate.name());
            String candidateSpec = escapeCsv(candidate.specialization());
            String status = escapeCsv(app.status().dbValue());
            
            csv.append(app.id()).append(",")
               .append(candidateName).append(",")
               .append(candidateSpec).append(",")
               .append(status).append("\n");
        }
        
        return csv.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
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
}
