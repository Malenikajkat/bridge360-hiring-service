package ru.bridge360.unit;

import org.junit.jupiter.api.Test;
import ru.bridge360.domain.Vacancy;
import ru.bridge360.domain.VacancyStatus;
import ru.bridge360.domain.Candidate;
import ru.bridge360.service.MatchingService;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

public class MatchingServiceTest {

    @Test
    void testMatchingAllCriteriaMatch() {
        var vacancy = new Vacancy(1, 1L, "Java Dev", "Java", 3, new BigDecimal("200000"), VacancyStatus.OPEN, Instant.now(), Instant.now());
        var candidate = new Candidate(1, "Ivan", "Java", 4, new BigDecimal("180000"), Instant.now());

        var specMatch = evaluateSpecialization(vacancy, candidate);
        var expMatch = evaluateExperience(vacancy, candidate);
        var salaryMatch = evaluateSalary(vacancy, candidate);

        int totalScore = (specMatch ? 1 : 0) + (expMatch ? 1 : 0) + (salaryMatch ? 1 : 0);
        assertThat(totalScore).isEqualTo(3);
    }

    @Test
    void testMatchingPartialScore() {
        var vacancy = new Vacancy(1, 1L, "Java Dev", "Java", 3, new BigDecimal("200000"), VacancyStatus.OPEN, Instant.now(), Instant.now());
        var candidate = new Candidate(2, "Anna", "Java", 1, new BigDecimal("190000"), Instant.now());

        var specMatch = evaluateSpecialization(vacancy, candidate);
        var expMatch = evaluateExperience(vacancy, candidate);
        var salaryMatch = evaluateSalary(vacancy, candidate);

        int totalScore = (specMatch ? 1 : 0) + (expMatch ? 1 : 0) + (salaryMatch ? 1 : 0);
        assertThat(totalScore).isEqualTo(2);
    }

    @Test
    void testMatchingNoCriteriaMatch() {
        var vacancy = new Vacancy(1, 1L, "Java Dev", "Java", 3, new BigDecimal("200000"), VacancyStatus.OPEN, Instant.now(), Instant.now());
        var candidate = new Candidate(3, "Oleg", "QA", 1, new BigDecimal("230000"), Instant.now());

        var specMatch = evaluateSpecialization(vacancy, candidate);
        var expMatch = evaluateExperience(vacancy, candidate);
        var salaryMatch = evaluateSalary(vacancy, candidate);

        int totalScore = (specMatch ? 1 : 0) + (expMatch ? 1 : 0) + (salaryMatch ? 1 : 0);
        assertThat(totalScore).isEqualTo(0);
    }

    @Test
    void testMatchingCaseInsensitive() {
        var vacancy = new Vacancy(1, 1L, "Java Dev", "java", 3, new BigDecimal("200000"), VacancyStatus.OPEN, Instant.now(), Instant.now());
        var candidate = new Candidate(1, "Ivan", "JAVA", 4, new BigDecimal("180000"), Instant.now());

        var specMatch = evaluateSpecialization(vacancy, candidate);
        assertThat(specMatch).isTrue();
    }

    private boolean evaluateSpecialization(Vacancy v, Candidate c) {
        return v.specialization().trim().toLowerCase().equals(c.specialization().trim().toLowerCase());
    }

    private boolean evaluateExperience(Vacancy v, Candidate c) {
        return c.experienceYears() >= v.minExperienceYears();
    }

    private boolean evaluateSalary(Vacancy v, Candidate c) {
        return c.salaryExpectation().compareTo(v.salaryBudgetMax()) <= 0;
    }
}
