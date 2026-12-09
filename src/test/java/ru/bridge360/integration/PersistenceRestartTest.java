package ru.bridge360.integration;

import org.junit.jupiter.api.*;
import ru.bridge360.support.ApiTestServer;
import ru.bridge360.support.HttpClientHelper;
import ru.bridge360.support.TestData;

import java.io.IOException;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class PersistenceRestartTest {

    private static ApiTestServer server;
    private static HttpClientHelper client;

    private static long companyAVacancyId;
    private static long companyBVacancyId;
    private static long candidateId;

    @BeforeAll
    static void setUp() throws IOException {
        server = ApiTestServer.start();
        client = server.client();
    }

    @AfterAll
    static void tearDown() {
        server.stop();
    }

    @Test
    void testVacancyPersistsAfterRestart() throws Exception {
        // Create vacancy in first server instance
        String vacancyBody = TestData.createVacancyRequest(
                "Java Developer at TechCorp",
                TestData.JAVA_SPECIALIZATION,
                TestData.MIN_EXPERIENCE,
                TestData.SALARY_BUDGET);
        String vacancyResponse = client.post("/api/vacancies", vacancyBody,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
        companyAVacancyId = client.extractId(vacancyResponse);

        // Verify vacancy exists
        String getResponse = client.get("/api/vacancies/" + companyAVacancyId,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(getResponse).contains(TestData.JAVA_VACANCY_TITLE);

        // Stop the server
        server.stop();

        // Start a new server instance with the same database
        server = ApiTestServer.start();
        client = server.client();

        // Verify vacancy still exists after restart
        String postRestartResponse = client.get("/api/vacancies/" + companyAVacancyId,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(postRestartResponse).contains(TestData.JAVA_VACANCY_TITLE);
        assertThat(postRestartResponse).contains("\"id\":" + companyAVacancyId);

        // Verify vacancy is still in the list
        String listResponse = client.get("/api/vacancies",
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(listResponse).contains(TestData.JAVA_VACANCY_TITLE);
    }

    @Test
    void testCandidatePersistsAfterRestart() throws Exception {
        // Create candidate in first server instance
        String candidateBody = TestData.createCandidateRequest(
                TestData.IVAN_NAME,
                TestData.IVAN_SPECIALIZATION,
                TestData.IVAN_EXPERIENCE,
                TestData.IVAN_SALARY);
        String candidateResponse = client.post("/api/candidates", candidateBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        candidateId = client.extractId(candidateResponse);

        // Verify candidate exists
        String getResponse = client.get("/api/candidates/" + candidateId,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(getResponse).contains(TestData.IVAN_NAME);

        // Stop the server
        server.stop();

        // Start a new server instance
        server = ApiTestServer.start();
        client = server.client();

        // Verify candidate still exists after restart
        String postRestartResponse = client.get("/api/candidates/" + candidateId,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(postRestartResponse).contains(TestData.IVAN_NAME);
        assertThat(postRestartResponse).contains("\"id\":" + candidateId);
    }

    @Test
    void testApplicationPersistsAfterRestart() throws Exception {
        // Create vacancy
        String vacancyBody = TestData.createVacancyRequest(
                "Java Developer at TechCorp",
                TestData.JAVA_SPECIALIZATION,
                TestData.MIN_EXPERIENCE,
                TestData.SALARY_BUDGET);
        String vacancyResponse = client.post("/api/vacancies", vacancyBody,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
        companyAVacancyId = client.extractId(vacancyResponse);

        // Create candidate
        String candidateBody = TestData.createCandidateRequest(
                TestData.IVAN_NAME,
                TestData.IVAN_SPECIALIZATION,
                TestData.IVAN_EXPERIENCE,
                TestData.IVAN_SALARY);
        String candidateResponse = client.post("/api/candidates", candidateBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        candidateId = client.extractId(candidateResponse);

        // Create application
        String appBody = TestData.createApplicationRequest(companyAVacancyId, candidateId);
        String appResponse = client.post("/api/applications", appBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        long applicationId = client.extractId(appResponse);
        assertThat(client.extractStatus(appResponse)).isEqualTo("proposed");

        // Stop the server
        server.stop();

        // Start a new server instance
        server = ApiTestServer.start();
        client = server.client();

        // Verify application still exists after restart
        String postRestartResponse = client.get("/api/applications/" + applicationId,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(postRestartResponse).contains("\"id\":" + applicationId);
        assertThat(postRestartResponse).contains("proposed");

        // Verify application is in the list for the vacancy
        String listResponse = client.get("/api/vacancies/" + companyAVacancyId + "/applications",
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(listResponse).contains("\"id\":" + applicationId);
    }

    @Test
    void testMultipleEntitiesPersistAfterRestart() throws Exception {
        // Create two vacancies
        String vacancyABody = TestData.createVacancyRequest(
                "Java Developer at TechCorp",
                TestData.JAVA_SPECIALIZATION,
                TestData.MIN_EXPERIENCE,
                TestData.SALARY_BUDGET);
        String vacancyAResponse = client.post("/api/vacancies", vacancyABody,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
        companyAVacancyId = client.extractId(vacancyAResponse);

        String vacancyBBody = TestData.createVacancyRequest(
                "Python Developer at StartupX",
                TestData.PYTHON_SPECIALIZATION,
                2,
                TestData.PYTHON_SALARY_BUDGET);
        String vacancyBResponse = client.post("/api/vacancies", vacancyBBody,
                TestData.COMPANY_ROLE, TestData.COMPANY_B_ID);
        companyBVacancyId = client.extractId(vacancyBResponse);

        // Create two candidates
        String candidateABody = TestData.createCandidateRequest(
                TestData.IVAN_NAME,
                TestData.IVAN_SPECIALIZATION,
                TestData.IVAN_EXPERIENCE,
                TestData.IVAN_SALARY);
        String candidateAResponse = client.post("/api/candidates", candidateABody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        candidateId = client.extractId(candidateAResponse);

        String candidateBBody = TestData.createCandidateRequest(
                TestData.ANNA_NAME,
                TestData.ANNA_SPECIALIZATION,
                TestData.ANNA_EXPERIENCE,
                TestData.ANNA_SALARY);
        String candidateBResponse = client.post("/api/candidates", candidateBBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        long candidateBId = client.extractId(candidateBResponse);

        // Stop the server
        server.stop();

        // Start a new server instance
        server = ApiTestServer.start();
        client = server.client();

        // Verify all vacancies persist
        String listResponse = client.get("/api/vacancies",
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(listResponse).contains(TestData.JAVA_VACANCY_TITLE);
        assertThat(listResponse).contains(TestData.PYTHON_VACANCY_TITLE);
        assertThat(listResponse).contains("\"id\":" + companyAVacancyId);
        assertThat(listResponse).contains("\"id\":" + companyBVacancyId);

        // Verify all candidates persist
        String candidateList = client.get("/api/candidates/" + candidateId,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(candidateList).contains(TestData.IVAN_NAME);

        String candidateBList = client.get("/api/candidates/" + candidateBId,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(candidateBList).contains(TestData.ANNA_NAME);
    }

    @Test
    void testVacancyStatusPersistsAfterRestart() throws Exception {
        // Create vacancy
        String vacancyBody = TestData.createVacancyRequest(
                "Java Developer at TechCorp",
                TestData.JAVA_SPECIALIZATION,
                TestData.MIN_EXPERIENCE,
                TestData.SALARY_BUDGET);
        String vacancyResponse = client.post("/api/vacancies", vacancyBody,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
        companyAVacancyId = client.extractId(vacancyResponse);
        assertThat(client.extractStatus(vacancyResponse)).isEqualTo("open");

        // Create candidate and application
        String candidateBody = TestData.createCandidateRequest(
                TestData.IVAN_NAME,
                TestData.IVAN_SPECIALIZATION,
                TestData.IVAN_EXPERIENCE,
                TestData.IVAN_SALARY);
        String candidateResponse = client.post("/api/candidates", candidateBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        candidateId = client.extractId(candidateResponse);

        String appBody = TestData.createApplicationRequest(companyAVacancyId, candidateId);
        String appResponse = client.post("/api/applications", appBody,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        long applicationId = client.extractId(appResponse);

        // Accept application
        String decisionBody = TestData.createDecisionRequest("");
        client.post("/api/applications/" + applicationId + "/decision", decisionBody,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);

        // Confirm offer
        client.post("/api/applications/" + applicationId + "/offer-confirm",
                "", TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);

        // Mark started
        client.post("/api/applications/" + applicationId + "/started",
                "", TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);

        // Stop the server
        server.stop();

        // Start a new server instance
        server = ApiTestServer.start();
        client = server.client();

        // Verify application status persisted
        String appDetail = client.get("/api/applications/" + applicationId,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        assertThat(appDetail).contains("started");
    }
}
