package ru.bridge360.support;

import java.math.BigDecimal;

public final class TestData {

    private TestData() {
    }

    public static final long COMPANY_A_ID = 1L;
    public static final long COMPANY_B_ID = 2L;
    public static final String COMPANY_A_NAME = "TechCorp";
    public static final String COMPANY_B_NAME = "StartupX";

    public static final String RECRUITER_ROLE = "RECRUITER";
    public static final String COMPANY_ROLE = "COMPANY";

    public static final String JAVA_VACANCY_TITLE = "Java Developer";
    public static final String JAVA_SPECIALIZATION = "Java";
    public static final int MIN_EXPERIENCE = 3;
    public static final BigDecimal SALARY_BUDGET = new BigDecimal("200000");

    public static final String IVAN_NAME = "Ivan";
    public static final String IVAN_SPECIALIZATION = "Java";
    public static final int IVAN_EXPERIENCE = 4;
    public static final BigDecimal IVAN_SALARY = new BigDecimal("180000");

    public static final String ANNA_NAME = "Anna";
    public static final String ANNA_SPECIALIZATION = "Java";
    public static final int ANNA_EXPERIENCE = 1;
    public static final BigDecimal ANNA_SALARY = new BigDecimal("190000");

    public static final String OLEG_NAME = "Oleg";
    public static final String OLEG_SPECIALIZATION = "QA";
    public static final int OLEG_EXPERIENCE = 1;
    public static final BigDecimal OLEG_SALARY = new BigDecimal("230000");

    public static final String PYTHON_VACANCY_TITLE = "Python Developer";
    public static final String PYTHON_SPECIALIZATION = "Python";
    public static final BigDecimal PYTHON_SALARY_BUDGET = new BigDecimal("250000");

    public static final String DIMITRY_NAME = "Dmitry";
    public static final String DIMITRY_SPECIALIZATION = "Python";
    public static final int DIMITRY_EXPERIENCE = 5;
    public static final BigDecimal DIMITRY_SALARY = new BigDecimal("220000");

    public static String createVacancyRequest(String title, String specialization, int minExp, BigDecimal salary) {
        return String.format(
            "{\"title\":\"%s\",\"specialization\":\"%s\",\"minExperienceYears\":%d,\"salaryBudgetMax\":%s}",
            title, specialization, minExp, salary);
    }

    public static String createCandidateRequest(String name, String specialization, int exp, BigDecimal salary) {
        return String.format(
            "{\"name\":\"%s\",\"specialization\":\"%s\",\"experienceYears\":%d,\"salaryExpectation\":%s}",
            name, specialization, exp, salary);
    }

    public static String createApplicationRequest(long vacancyId, long candidateId) {
        return String.format(
            "{\"vacancyId\":%d,\"candidateId\":%d}",
            vacancyId, candidateId);
    }

    public static String createDecisionRequest(String reason) {
        return String.format(
            "{\"reason\":\"%s\"}",
            reason != null ? reason : "");
    }
}
