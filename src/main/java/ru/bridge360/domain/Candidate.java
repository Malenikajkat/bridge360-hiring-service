package ru.bridge360.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Candidate(
        long id,
        String name,
        String specialization,
        int experienceYears,
        BigDecimal salaryExpectation,
        Instant createdAt) {

    public Candidate withId(long newId) {
        return new Candidate(newId, name, specialization, experienceYears, salaryExpectation, createdAt);
    }
}
