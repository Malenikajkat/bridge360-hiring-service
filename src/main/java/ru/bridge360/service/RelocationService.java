package ru.bridge360.service;

import ru.bridge360.common.error.NotFoundException;
import ru.bridge360.db.TransactionTemplate;
import ru.bridge360.domain.Application;
import ru.bridge360.domain.RelocationItem;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.RelocationRepository;

import java.sql.Connection;
import java.time.Instant;
import java.util.List;

public final class RelocationService {

    private final RelocationRepository relocationRepository;
    private final ApplicationRepository applicationRepository;
    private final TransactionTemplate transactionTemplate;

    public RelocationService(RelocationRepository relocationRepository,
                             ApplicationRepository applicationRepository,
                             TransactionTemplate transactionTemplate) {
        this.relocationRepository = relocationRepository;
        this.applicationRepository = applicationRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public List<RelocationItem> getItems(long applicationId) {
        applicationRepository.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Application not found: " + applicationId));
        return relocationRepository.findByApplicationId(applicationId);
    }

    public RelocationItem markCompleted(long applicationId, String itemName) {
        applicationRepository.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Application not found: " + applicationId));

        return transactionTemplate.inTransaction((Connection connection) -> {
            List<RelocationItem> items = relocationRepository.findByApplicationId(applicationId);
            RelocationItem target = items.stream()
                    .filter(i -> i.itemName().equals(itemName))
                    .findFirst()
                    .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Relocation item not found: " + itemName));

            if (!target.completed()) {
                relocationRepository.updateCompleted(connection, applicationId, itemName, true);
            }

            return new RelocationItem(target.id(), target.applicationId(),
                    target.itemName(), true, Instant.now());
        });
    }
}
