package ru.bridge360.domain;

import java.time.Instant;

public record RelocationItem(
        long id,
        long applicationId,
        String itemName,
        boolean completed,
        Instant completedAt) {
}
