package ru.bridge360.integration;

import org.junit.jupiter.api.*;
import ru.bridge360.support.ApiTestServer;
import ru.bridge360.support.HttpClientHelper;
import ru.bridge360.support.TestData;

import java.io.IOException;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class ApplicationFlowApiTest {

    private static ApiTestServer server;
    private static HttpClientHelper client;

    private long vacancyId;
    private long candidateId;
    private long applicationId;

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
    void createTestData() throws Exception {
        String vacancyBody = TestData.createVacancyRequest(
                TestData.JAVA_VACANCY_TITLE,
                TestData.JAVA_SPECIALIZATION,
                TestData.MIN_EXPERIENCE,
                TestData.SALARY_BUDGET);
        String vacancyResponse = client.post("/api/vacancies", vacancyBody,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
        vacancyId = client.extractId(vacancyResponse);

        String candidateBody = TestData.createCandidateRequest(
                TestData.IVAN_NAME,
                TestData.IVAN_SPECIALIZATION,
                TestData.IVAN_EXPERIENCE,
                TestData.IVAN_SALARY);
        String candidateResponse = client.post("/api/candidates", candidateBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        candidateId = client.extractId(candidateResponse);
    }

    @Test
    void testFullApplicationFlow() throws Exception {
        // Step 1: Create application (PROPOSED)
        String createBody = TestData.createApplicationRequest(vacancyId, candidateId);
        String createResponse = client.post("/api/applications", createBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(client.extractStatus(createResponse)).isEqualTo("proposed");
        applicationId = client.extractId(createResponse);

        // Step 2: Accept application (ACCEPTED)
        String acceptBody = TestData.createDecisionRequest("");
        String acceptResponse = client.post("/api/applications/" + applicationId + "/decision", acceptBody,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
        assertThat(client.extractStatus(acceptResponse)).isEqualTo("accepted");

        // Step 3: Confirm offer (OFFER_CONFIRMED)
        String offerResponse = client.post("/api/applications/" + applicationId + "/offer-confirm",
                "", TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
        assertThat(client.extractStatus(offerResponse)).isEqualTo("offer_confirmed");

        // Step 4: Mark as started (STARTED)
        String startedResponse = client.post("/api/applications/" + applicationId + "/started",
                "", TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(client.extractStatus(startedResponse)).isEqualTo("started");

        // Step 5: Verify application detail
        String detailResponse = client.get("/api/applications/" + applicationId,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(detailResponse).contains(TestData.IVAN_NAME);
        assertThat(detailResponse).contains(TestData.JAVA_VACANCY_TITLE);

        // Step 6: Verify application history
        String historyResponse = client.get("/api/applications/" + applicationId + "/history",
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(historyResponse).contains("history");
        assertThat(historyResponse).contains("proposed");
        assertThat(historyResponse).contains("accepted");
        assertThat(historyResponse).contains("offer_confirmed");
        assertThat(historyResponse).contains("started");
    }

    @Test
    void testRejectApplicationFlow() throws Exception {
        // Create application
        String createBody = TestData.createApplicationRequest(vacancyId, candidateId);
        String createResponse = client.post("/api/applications", createBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        applicationId = client.extractId(createResponse);
        assertThat(client.extractStatus(createResponse)).isEqualTo("proposed");

        // Reject application
        String rejectBody = TestData.createDecisionRequest("Not a good fit");
        String rejectResponse = client.post("/api/applications/" + applicationId + "/decision", rejectBody,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
        assertThat(client.extractStatus(rejectResponse)).isEqualTo("rejected");

        // Verify cannot transition from rejected
        String rejectBody2 = TestData.createDecisionRequest("");
        int statusCode = client.postRawStatus("/api/applications/" + applicationId + "/decision", rejectBody2,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
        assertThat(statusCode).isEqualTo(400);
    }

    @Test
    void testCannotCreateDuplicateApplication() throws Exception {
        String createBody = TestData.createApplicationRequest(vacancyId, candidateId);

        String firstResponse = client.post("/api/applications", createBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(client.extractStatus(firstResponse)).isEqualTo("proposed");

        int statusCode = client.postRawStatus("/api/applications", createBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(statusCode).isEqualTo(409);
    }

    @Test
    void testApplicationListForVacancy() throws Exception {
        String createBody = TestData.createApplicationRequest(vacancyId, candidateId);
        client.post("/api/applications", createBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);

        String listResponse = client.get("/api/vacancies/" + vacancyId + "/applications",
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(listResponse).contains("proposed");
        assertThat(listResponse).contains(String.valueOf(candidateId));
    }

    @Test
    void testCloseVacancyAfterStarted() throws Exception {
        // Create and accept application
        String createBody = TestData.createApplicationRequest(vacancyId, candidateId);
        String createResponse = client.post("/api/applications", createBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        applicationId = client.extractId(createResponse);

        String acceptBody = TestData.createDecisionRequest("");
        client.post("/api/applications/" + applicationId + "/decision", acceptBody,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);

        String offerResponse = client.post("/api/applications/" + applicationId + "/offer-confirm",
                "", TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
        assertThat(client.extractStatus(offerResponse)).isEqualTo("offer_confirmed");

        String startedResponse = client.post("/api/applications/" + applicationId + "/started",
                "", TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(client.extractStatus(startedResponse)).isEqualTo("started");

        // Close vacancy
        String closeResponse = client.post("/api/vacancies/" + vacancyId + "/close",
                "", TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(closeResponse).contains("closed");
    }
}
