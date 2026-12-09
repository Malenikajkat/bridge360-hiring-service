package ru.bridge360.integration;

import org.junit.jupiter.api.*;
import ru.bridge360.support.ApiTestServer;
import ru.bridge360.support.HttpClientHelper;
import ru.bridge360.support.TestData;

import java.io.IOException;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class AnalyticsApiTest {

    private static ApiTestServer server;
    private static HttpClientHelper client;

    private long companyAVacancyId;
    private long companyBVacancyId;
    private long candidateId;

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
    void setupTestData() throws Exception {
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

        // Create a candidate
        String candidateBody = TestData.createCandidateRequest(
                TestData.IVAN_NAME,
                TestData.IVAN_SPECIALIZATION,
                TestData.IVAN_EXPERIENCE,
                TestData.IVAN_SALARY);
        String candidateResponse = client.post("/api/candidates", candidateBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        candidateId = client.extractId(candidateResponse);

        // Create an application for Company A's vacancy
        String appBody = TestData.createApplicationRequest(companyAVacancyId, candidateId);
        client.post("/api/applications", appBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);

        // Accept the application
        String decisionBody = TestData.createDecisionRequest("");
        client.post("/api/applications/1/decision", decisionBody,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
    }

    @Test
    void testRecruiterAnalyticsIncludesAllVacancies() throws Exception {
        String response = client.get("/api/analytics",
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);

        assertThat(response).contains("open");
        assertThat(response).contains("closed");
        assertThat(response).contains("applicationsByStatus");
        assertThat(response).contains("proposed");
        assertThat(response).contains("accepted");
    }

    @Test
    void testCompanyAnalyticsOnlyIncludesOwnVacancies() throws Exception {
        // Company A analytics should show 1 open vacancy (its own)
        String companyAResponse = client.get("/api/analytics",
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);

        assertThat(companyAResponse).contains("open");
        // Company A has 1 open vacancy
        assertThat(companyAResponse).contains("\"open\":1");

        // Company B analytics should show 1 open vacancy (its own)
        String companyBResponse = client.get("/api/analytics",
                TestData.COMPANY_ROLE, TestData.COMPANY_B_ID);

        assertThat(companyBResponse).contains("open");
        assertThat(companyBResponse).contains("\"open\":1");
    }

    @Test
    void testRecruiterSeesAllApplicationStatuses() throws Exception {
        String response = client.get("/api/analytics",
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);

        // Should have counts for all statuses
        assertThat(response).contains("proposed");
        assertThat(response).contains("accepted");
        assertThat(response).contains("rejected");
        assertThat(response).contains("offer_confirmed");
        assertThat(response).contains("started");
    }

    @Test
    void testCompanyAnalyticsOnlyShowsOwnApplicationStatuses() throws Exception {
        // Company A has 1 proposed + 1 accepted application
        String companyAResponse = client.get("/api/analytics",
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);

        // Company B has 0 applications
        String companyBResponse = client.get("/api/analytics",
                TestData.COMPANY_ROLE, TestData.COMPANY_B_ID);

        // Company B should have 0 for all statuses
        assertThat(companyBResponse).contains("\"proposed\":0");
        assertThat(companyBResponse).contains("\"accepted\":0");
    }

    @Test
    void testAnalyticsEmptyState() throws Exception {
        // Create a fresh server state by testing with a company that has no data
        // Start a new request with Company B (which has a vacancy but no applications)
        String response = client.get("/api/analytics",
                TestData.COMPANY_ROLE, TestData.COMPANY_B_ID);

        assertThat(response).contains("\"open\":1");
        assertThat(response).contains("\"closed\":0");
    }

    @Test
    void testRecruiterVsCompanyAnalyticsDifference() throws Exception {
        String recruiterResponse = client.get("/api/analytics",
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);

        String companyAResponse = client.get("/api/analytics",
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);

        // Both should have the same vacancy counts for Company A's data
        assertThat(recruiterResponse).contains("\"open\":2"); // Both vacancies are open
        assertThat(companyAResponse).contains("\"open\":1"); // Only Company A's vacancy
    }
}
