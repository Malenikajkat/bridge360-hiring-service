package ru.bridge360.service;

import ru.bridge360.common.error.ForbiddenException;
import ru.bridge360.common.error.NotFoundException;
import ru.bridge360.domain.Role;
import ru.bridge360.domain.Vacancy;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.CompanyRepository;
import ru.bridge360.repository.VacancyRepository;

import java.util.List;

public final class AccessGuard {

    private AccessGuard() {
    }

    public static void requireRecruiter(Role role) {
        if (role != Role.RECRUITER) {
            throw new ForbiddenException("FORBIDDEN", "Recruiter role required");
        }
    }

    public static void requireCompany(Role role) {
        if (role != Role.COMPANY) {
            throw new ForbiddenException("FORBIDDEN", "Company role required");
        }
    }

    public static void requireOwnVacancy(Vacancy vacancy, Long companyId) {
        if (vacancy.companyId() != companyId) {
            throw new ForbiddenException("FORBIDDEN", "Company does not own this vacancy");
        }
    }

    public static Vacancy requireVacancyExists(Vacancy vacancy) {
        if (vacancy == null) {
            throw new NotFoundException("NOT_FOUND", "Vacancy not found");
        }
        return vacancy;
    }

    public static void requireCompanyExists(CompanyRepository companyRepository, Long companyId) {
        if (companyId == null || !companyRepository.existsById(companyId)) {
            throw new NotFoundException("NOT_FOUND", "Company not found");
        }
    }

    public static void requireVacancyOpen(Vacancy vacancy) {
        if (vacancy.status() != ru.bridge360.domain.VacancyStatus.OPEN) {
            throw new ForbiddenException("FORBIDDEN", "Cannot modify closed vacancy");
        }
    }

    public static void requireVacancyHasStartedApplication(ApplicationRepository applicationRepository, long vacancyId) {
        List<ru.bridge360.domain.Application> applications = applicationRepository.findByVacancyId(vacancyId);
        boolean hasStarted = applications.stream()
                .anyMatch(a -> a.status() == ru.bridge360.domain.ApplicationStatus.STARTED);
        if (!hasStarted) {
            throw new ForbiddenException("FORBIDDEN", "Cannot close vacancy without a started application");
        }
    }
}
