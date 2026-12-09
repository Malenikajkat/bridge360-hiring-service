package ru.bridge360.service;

import ru.bridge360.common.error.BadRequestException;
import ru.bridge360.common.error.NotFoundException;
import ru.bridge360.common.validation.Validator;
import ru.bridge360.db.TransactionTemplate;
import ru.bridge360.domain.Company;
import ru.bridge360.domain.Vacancy;
import ru.bridge360.domain.VacancyStatus;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.CompanyRepository;
import ru.bridge360.repository.VacancyRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.Instant;
import java.util.List;

public final class VacancyService {

    private final VacancyRepository vacancyRepository;
    private final CompanyRepository companyRepository;
    private final ApplicationRepository applicationRepository;
    private final TransactionTemplate transactionTemplate;

    public VacancyService(VacancyRepository vacancyRepository,
                          CompanyRepository companyRepository,
                          ApplicationRepository applicationRepository,
                          TransactionTemplate transactionTemplate) {
        this.vacancyRepository = vacancyRepository;
        this.companyRepository = companyRepository;
        this.applicationRepository = applicationRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public Vacancy create(long companyId, String title, String specialization,
                          int minExperienceYears, BigDecimal salaryBudgetMax) {
        Validator.requireNotBlank(title, "title");
        Validator.requireNotBlank(specialization, "specialization");
        Validator.requireNonNegativeInt(minExperienceYears, "minExperienceYears");
        Validator.requirePositiveDecimal(salaryBudgetMax, "salaryBudgetMax");
        AccessGuard.requireCompanyExists(companyRepository, companyId);

        Vacancy vacancy = new Vacancy(0, companyId, title, specialization,
                minExperienceYears, salaryBudgetMax, VacancyStatus.OPEN, Instant.now(), Instant.now());
        return transactionTemplate.inTransaction((Connection connection) ->
                vacancyRepository.insert(connection, vacancy));
    }

    public Vacancy getById(long id) {
        return vacancyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Vacancy not found: " + id));
    }

    public List<Vacancy> findAll() {
        return vacancyRepository.findAll();
    }

    public List<Vacancy> findByCompanyId(long companyId) {
        return vacancyRepository.findByCompanyId(companyId);
    }

    public void close(long vacancyId) {
        transactionTemplate.inTransaction((Connection connection) -> {
            Vacancy vacancy = vacancyRepository.findById(connection, vacancyId)
                    .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Vacancy not found: " + vacancyId));
            if (vacancy.status() != VacancyStatus.OPEN) {
                throw new BadRequestException("INVALID_STATE", "Vacancy is already closed");
            }
            if (!vacancyHasStartedApplication(vacancyId)) {
                throw new BadRequestException("INVALID_STATE", "Cannot close vacancy without a started application");
            }
            vacancyRepository.updateStatus(connection, vacancyId, VacancyStatus.CLOSED);
            return null;
        });
    }

    private boolean vacancyHasStartedApplication(long vacancyId) {
        List<ru.bridge360.domain.Application> applications = applicationRepository.findByVacancyId(vacancyId);
        return applications.stream()
                .anyMatch(a -> a.status() == ru.bridge360.domain.ApplicationStatus.STARTED);
    }
}
