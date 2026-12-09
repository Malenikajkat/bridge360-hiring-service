package ru.bridge360.dto;

import ru.bridge360.domain.Vacancy;

import java.math.BigDecimal;

public final class VacancyDtos {

    private VacancyDtos() {
    }

    public record CreateVacancyRequest(
            String title,
            String specialization,
            Integer minExperienceYears,
            BigDecimal salaryBudgetMax) {
    }

    public record VacancyResponse(
            long id,
            long companyId,
            String title,
            String specialization,
            int minExperienceYears,
            BigDecimal salaryBudgetMax,
            String status) {

        public static VacancyResponse from(Vacancy vacancy) {
            return new VacancyResponse(
                    vacancy.id(),
                    vacancy.companyId(),
                    vacancy.title(),
                    vacancy.specialization(),
                    vacancy.minExperienceYears(),
                    vacancy.salaryBudgetMax(),
                    vacancy.status().dbValue());
        }
    }
}
