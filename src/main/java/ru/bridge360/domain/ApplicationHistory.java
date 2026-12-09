package ru.bridge360.domain;

import java.time.Instant;

public record ApplicationHistory(
        long id,
        long applicationId,
        String fromStatus,
        String toStatus,
        String role,
        String reason,
        Instant createdAt) {
}
