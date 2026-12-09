package ru.bridge360.service;

import ru.bridge360.common.error.BadRequestException;
import ru.bridge360.common.error.NotFoundException;
import ru.bridge360.domain.Application;
import ru.bridge360.domain.ApplicationStatus;
import ru.bridge360.domain.Vacancy;
import ru.bridge360.domain.VacancyStatus;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.VacancyRepository;

import java.util.*;
import java.util.stream.Collectors;

public final class AnalyticsService {

    private final VacancyRepository vacancyRepository;
    private final ApplicationRepository applicationRepository;

    public AnalyticsService(VacancyRepository vacancyRepository,
                            ApplicationRepository applicationRepository) {
        this.vacancyRepository = vacancyRepository;
        this.applicationRepository = applicationRepository;
    }

    public SummaryResponse getRecruiterSummary() {
        List<Vacancy> allVacancies = vacancyRepository.findAll();
        List<Application> allApplications = applicationRepository.findAll();

        int open = (int) allVacancies.stream().filter(v -> v.status() == VacancyStatus.OPEN).count();
        int closed = (int) allVacancies.stream().filter(v -> v.status() == VacancyStatus.CLOSED).count();

        Map<String, Integer> appByStatus = new HashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            long count = allApplications.stream()
                    .filter(a -> a.status() == status)
                    .count();
            appByStatus.put(status.dbValue(), (int) count);
        }

        return new SummaryResponse(open, closed, appByStatus);
    }

    public SummaryResponse getCompanySummary(Long companyId) {
        List<Vacancy> companyVacancies = vacancyRepository.findByCompanyId(companyId);
        List<Long> vacancyIds = companyVacancies.stream().map(Vacancy::id).collect(Collectors.toList());

        int open = (int) companyVacancies.stream().filter(v -> v.status() == VacancyStatus.OPEN).count();
        int closed = (int) companyVacancies.stream().filter(v -> v.status() == VacancyStatus.CLOSED).count();

        List<Application> allApplications = applicationRepository.findAll();
        Map<String, Integer> appByStatus = new HashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            long count = allApplications.stream()
                    .filter(a -> vacancyIds.contains(a.vacancyId()) && a.status() == status)
                    .count();
            appByStatus.put(status.dbValue(), (int) count);
        }

        return new SummaryResponse(open, closed, appByStatus);
    }

    public PerVacancyResponse getPerVacancyAnalytics(List<Long> vacancyIds) {
        if (vacancyIds.isEmpty()) {
            return new PerVacancyResponse(List.of());
        }

        List<Vacancy> vacancies = vacancyRepository.findAll().stream()
                .filter(v -> vacancyIds.contains(v.id()))
                .collect(Collectors.toList());

        List<Application> applications = applicationRepository.findAll();

        List<PerVacancyItem> result = vacancies.stream().map(vacancy -> {
            List<Application> vacApplications = applications.stream()
                    .filter(a -> a.vacancyId() == vacancy.id())
                    .collect(Collectors.toList());

            Map<String, Integer> statusBreakdown = new HashMap<>();
            for (ApplicationStatus status : ApplicationStatus.values()) {
                long count = vacApplications.stream()
                        .filter(a -> a.status() == status)
                        .count();
                statusBreakdown.put(status.dbValue(), (int) count);
            }

            return new PerVacancyItem(
                    vacancy.id(),
                    vacancy.title(),
                    vacApplications.size(),
                    statusBreakdown);
        }).collect(Collectors.toList());

        return new PerVacancyResponse(result);
    }

    public record SummaryResponse(int openVacancies, int closedVacancies,
                                  Map<String, Integer> applicationsByStatus) {
    }

    public record PerVacancyResponse(List<PerVacancyItem> analytics) {
    }

    public record PerVacancyItem(long vacancyId, String vacancyTitle,
                                 int totalProposals,
                                 Map<String, Integer> statusBreakdown) {
    }
}
