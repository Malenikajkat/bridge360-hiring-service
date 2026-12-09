package ru.bridge360.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Vacancy(
        long id,
        long companyId,
        String title,
        String specialization,
        int minExperienceYears,
        BigDecimal salaryBudgetMax,
        VacancyStatus status,
        Instant createdAt,
        Instant updatedAt) {

    public Vacancy withId(long newId) {
        return new Vacancy(newId, companyId, title, specialization, minExperienceYears, salaryBudgetMax, status, createdAt, updatedAt);
    }

    public Vacancy withStatus(VacancyStatus newStatus) {
        return new Vacancy(id, companyId, title, specialization, minExperienceYears, salaryBudgetMax, newStatus, createdAt, updatedAt);
    }
}
