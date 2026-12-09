package ru.bridge360.dto;

import ru.bridge360.domain.Candidate;

import java.math.BigDecimal;

public final class CandidateDtos {

    private CandidateDtos() {
    }

    public record CreateCandidateRequest(
            String name,
            String specialization,
            Integer experienceYears,
            BigDecimal salaryExpectation) {
    }

    public record CandidateResponse(
            long id,
            String name,
            String specialization,
            int experienceYears,
            BigDecimal salaryExpectation) {

        public static CandidateResponse from(Candidate candidate) {
            return new CandidateResponse(
                    candidate.id(),
                    candidate.name(),
                    candidate.specialization(),
                    candidate.experienceYears(),
                    candidate.salaryExpectation());
        }
    }
}
