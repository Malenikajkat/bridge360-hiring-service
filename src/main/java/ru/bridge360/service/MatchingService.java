package ru.bridge360.service;

import ru.bridge360.common.error.BadRequestException;
import ru.bridge360.common.error.NotFoundException;
import ru.bridge360.domain.*;
import ru.bridge360.dto.MatchingDtos;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.CandidateRepository;
import ru.bridge360.repository.VacancyRepository;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class MatchingService {

    private final CandidateRepository candidateRepository;
    private final VacancyRepository vacancyRepository;
    private final ApplicationRepository applicationRepository;

    public MatchingService(CandidateRepository candidateRepository,
                           VacancyRepository vacancyRepository,
                           ApplicationRepository applicationRepository) {
        this.candidateRepository = candidateRepository;
        this.vacancyRepository = vacancyRepository;
        this.applicationRepository = applicationRepository;
    }

    public List<MatchingDtos.MatchingResult> match(long vacancyId) {
        Vacancy vacancy = vacancyRepository.findById(vacancyId)
                .orElseThrow(() -> new NotFoundException("NOT_FOUND", "Vacancy not found: " + vacancyId));

        if (vacancy.status() != VacancyStatus.OPEN) {
            throw new BadRequestException("INVALID_STATE", "Matching is only available for open vacancies");
        }

        List<Candidate> allCandidates = candidateRepository.findAll();

        return allCandidates.stream()
                .map(candidate -> evaluate(vacancy, candidate))
                .sorted(Comparator.comparingInt(MatchingDtos.MatchingResult::totalScore).reversed()
                        .thenComparingInt(r -> (int) r.candidateId()))
                .collect(Collectors.toList());
    }

    private MatchingDtos.MatchingResult evaluate(Vacancy vacancy, Candidate candidate) {
        MatchingDtos.SpecializationMatch specMatch = evaluateSpecialization(vacancy, candidate);
        MatchingDtos.ExperienceMatch expMatch = evaluateExperience(vacancy, candidate);
        MatchingDtos.SalaryMatch salaryMatch = evaluateSalary(vacancy, candidate);

        int totalScore = (specMatch.matched() ? 1 : 0)
                + (expMatch.matched() ? 1 : 0)
                + (salaryMatch.matched() ? 1 : 0);

        return new MatchingDtos.MatchingResult(
                candidate.id(),
                candidate.name(),
                candidate.specialization(),
                candidate.experienceYears(),
                candidate.salaryExpectation(),
                totalScore,
                specMatch,
                expMatch,
                salaryMatch);
    }

    private MatchingDtos.SpecializationMatch evaluateSpecialization(Vacancy vacancy, Candidate candidate) {
        boolean matched = normalize(vacancy.specialization()).equals(normalize(candidate.specialization()));
        String explanation = matched
                ? "Specialization matches: " + candidate.specialization()
                : "Specialization mismatch: vacancy='" + vacancy.specialization() + "', candidate='" + candidate.specialization() + "'";
        return new MatchingDtos.SpecializationMatch(matched, explanation);
    }

    private MatchingDtos.ExperienceMatch evaluateExperience(Vacancy vacancy, Candidate candidate) {
        boolean matched = candidate.experienceYears() >= vacancy.minExperienceYears();
        String explanation = matched
                ? "Experience sufficient: " + candidate.experienceYears() + " >= " + vacancy.minExperienceYears() + " years"
                : "Experience insufficient: " + candidate.experienceYears() + " < " + vacancy.minExperienceYears() + " years";
        return new MatchingDtos.ExperienceMatch(matched, explanation);
    }

    private MatchingDtos.SalaryMatch evaluateSalary(Vacancy vacancy, Candidate candidate) {
        boolean matched = candidate.salaryExpectation().compareTo(vacancy.salaryBudgetMax()) <= 0;
        String explanation = matched
                ? "Salary within budget: " + candidate.salaryExpectation() + " <= " + vacancy.salaryBudgetMax()
                : "Salary exceeds budget: " + candidate.salaryExpectation() + " > " + vacancy.salaryBudgetMax();
        return new MatchingDtos.SalaryMatch(matched, explanation);
    }

    private String normalize(String value) {
        return value.trim().toLowerCase();
    }
}
