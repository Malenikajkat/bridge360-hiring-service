package ru.bridge360.dto;

import ru.bridge360.domain.RelocationItem;

import java.time.Instant;
import java.util.List;

public final class RelocationDtos {

    private RelocationDtos() {
    }

    public record RelocationItemResponse(
            long id,
            long applicationId,
            String itemName,
            boolean completed,
            Instant completedAt) {

        public static RelocationItemResponse from(RelocationItem item) {
            return new RelocationItemResponse(
                    item.id(),
                    item.applicationId(),
                    item.itemName(),
                    item.completed(),
                    item.completedAt());
        }
    }

    public record RelocationItemListResponse(List<RelocationItemResponse> items) {
    }
}
