package ru.bridge360.dto;

import java.math.BigDecimal;

public final class MatchingDtos {

    private MatchingDtos() {
    }

    public record MatchingResult(
            long candidateId,
            String candidateName,
            String specialization,
            int experienceYears,
            BigDecimal salaryExpectation,
            int totalScore,
            SpecializationMatch specializationMatch,
            ExperienceMatch experienceMatch,
            SalaryMatch salaryMatch) {
    }

    public record SpecializationMatch(boolean matched, String explanation) {
    }

    public record ExperienceMatch(boolean matched, String explanation) {
    }

    public record SalaryMatch(boolean matched, String explanation) {
    }
}
