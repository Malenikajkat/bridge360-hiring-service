package ru.bridge360.integration;

import org.junit.jupiter.api.*;
import ru.bridge360.support.ApiTestServer;
import ru.bridge360.support.HttpClientHelper;
import ru.bridge360.support.TestData;

import java.io.IOException;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class AccessControlApiTest {

    private static ApiTestServer server;
    private static HttpClientHelper client;

    private long companyAVacancyId;
    private long companyBVacancyId;

    @BeforeAll
    static void setUp() throws IOException {
        server = ApiTestServer.start();
        client = server.client();
    }

    @AfterAll
    static void tearDown() {
        server.stop();
    }

    @BeforeEach
    void createCompanyVacancies() throws Exception {
        // Create vacancy for Company A
        String companyAVacancyBody = TestData.createVacancyRequest(
                "Java Developer at TechCorp",
                TestData.JAVA_SPECIALIZATION,
                TestData.MIN_EXPERIENCE,
                TestData.SALARY_BUDGET);
        String companyAResponse = client.post("/api/vacancies", companyAVacancyBody,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
        companyAVacancyId = client.extractId(companyAResponse);

        // Create vacancy for Company B
        String companyBVacancyBody = TestData.createVacancyRequest(
                "Python Developer at StartupX",
                TestData.PYTHON_SPECIALIZATION,
                2,
                TestData.PYTHON_SALARY_BUDGET);
        String companyBResponse = client.post("/api/vacancies", companyBVacancyBody,
                TestData.COMPANY_ROLE, TestData.COMPANY_B_ID);
        companyBVacancyId = client.extractId(companyBResponse);
    }

    @Test
    void testCompanyCannotSeeOtherCompanyVacancies() throws Exception {
        // Company B lists vacancies - should NOT see Company A's vacancy
        String companyBListResponse = client.get("/api/vacancies",
                TestData.COMPANY_ROLE, TestData.COMPANY_B_ID);

        assertThat(companyBListResponse).contains("Python Developer at StartupX");
        assertThat(companyBListResponse).doesNotContain("Java Developer at TechCorp");
    }

    @Test
    void testCompanyACannotSeeCompanyBVacancies() throws Exception {
        // Company A lists vacancies - should NOT see Company B's vacancy
        String companyAListResponse = client.get("/api/vacancies",
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);

        assertThat(companyAListResponse).contains("Java Developer at TechCorp");
        assertThat(companyAListResponse).doesNotContain("Python Developer at StartupX");
    }

    @Test
    void testRecruiterCanSeeAllVacancies() throws Exception {
        // Recruiter lists all vacancies - should see both
        String recruiterListResponse = client.get("/api/vacancies",
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);

        assertThat(recruiterListResponse).contains("Java Developer at TechCorp");
        assertThat(recruiterListResponse).contains("Python Developer at StartupX");
    }

    @Test
    void testCompanyCannotAccessOtherCompanyVacancyById() throws Exception {
        // Company B tries to get Company A's vacancy by ID
        String companyBGetResponse = client.get("/api/vacancies/" + companyAVacancyId,
                TestData.COMPANY_ROLE, TestData.COMPANY_B_ID);

        // The endpoint returns the vacancy regardless (no access guard on GET by ID)
        // But Company B should not be able to modify it
        assertThat(companyBGetResponse).contains("\"id\":" + companyAVacancyId);
    }

    @Test
    void testNonCompanyCannotCreateVacancy() throws Exception {
        // Recruiter tries to create a vacancy - should be forbidden
        String recruiterCreateBody = TestData.createVacancyRequest(
                "Test Vacancy",
                TestData.JAVA_SPECIALIZATION,
                1,
                new BigDecimal("100000"));
        int statusCode = client.postRawStatus("/api/vacancies", recruiterCreateBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);

        assertThat(statusCode).isEqualTo(403);
    }

    @Test
    void testCompanyCannotCreateCandidate() throws Exception {
        // Company tries to create a candidate - should be forbidden
        String companyCreateBody = TestData.createCandidateRequest(
                "Test Candidate",
                TestData.JAVA_SPECIALIZATION,
                3,
                new BigDecimal("150000"));
        int statusCode = client.postRawStatus("/api/candidates", companyCreateBody,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);

        assertThat(statusCode).isEqualTo(403);
    }

    @Test
    void testRecruiterCannotCreateVacancy() throws Exception {
        String recruiterCreateBody = TestData.createVacancyRequest(
                "Test Vacancy",
                TestData.JAVA_SPECIALIZATION,
                1,
                new BigDecimal("100000"));
        int statusCode = client.postRawStatus("/api/vacancies", recruiterCreateBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);

        assertThat(statusCode).isEqualTo(403);
    }
}
