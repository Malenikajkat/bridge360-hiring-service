package ru.bridge360.domain;

import java.time.Instant;

public record Application(
        long id,
        long vacancyId,
        long candidateId,
        ApplicationStatus status,
        Instant createdAt,
        Instant updatedAt) {

    public Application withId(long newId) {
        return new Application(newId, vacancyId, candidateId, status, createdAt, updatedAt);
    }

    public Application withStatus(ApplicationStatus newStatus) {
        return new Application(id, vacancyId, candidateId, newStatus, createdAt, updatedAt);
    }
}
