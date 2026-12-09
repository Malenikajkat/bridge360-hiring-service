package ru.bridge360.service;

import ru.bridge360.common.error.BadRequestException;
import ru.bridge360.common.error.NotFoundException;
import ru.bridge360.common.validation.Validator;
import ru.bridge360.db.TransactionTemplate;
import ru.bridge360.domain.Candidate;
import ru.bridge360.repository.CandidateRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.Instant;
import java.util.List;

public final class CandidateService {

    private final CandidateRepository candidateRepository;
    private final TransactionTemplate transactionTemplate;

    public CandidateService(CandidateRepository candidateRepository, TransactionTemplate transactionTemplate) {
        this.candidateRepository = candidateRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public Candidate create(String name, String specialization, int experienceYears,
                            BigDecimal salaryExpectation) {
        Validator.requireNotBlank(name, "name");
        Validator.requireNotBlank(specialization, "specialization");
        Validator.requireNonNegativeInt(experienceYears, "experienceYears");
        Validator.requirePositiveDecimal(salaryExpectation, "salaryExpectation");

        Candidate candidate = new Candidate(0, name, specialization,
                experienceYears, salaryExpectation, Instant.now());
        return transactionTemplate.inTransaction((Connection connection) ->
                candidateRepository.insert(connection, candidate));
    }

    public Candidate getById(long id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Candidate not found: " + id));
    }

    public List<Candidate> findAll() {
        return candidateRepository.findAll();
    }

    public boolean isProposedToCompany(long candidateId, long companyId) {
        return candidateRepository.isProposedToCompany(candidateId, companyId);
    }
}
