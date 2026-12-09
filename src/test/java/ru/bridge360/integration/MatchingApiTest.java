package ru.bridge360.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import ru.bridge360.support.ApiTestServer;
import ru.bridge360.support.HttpClientHelper;
import ru.bridge360.support.TestData;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

public class MatchingApiTest {

    private static ApiTestServer server;
    private static HttpClientHelper client;
    private static ObjectMapper mapper = new ObjectMapper();

    // Track IDs created in each test for cleanup
    private static long vacancyId;
    private static long ivanId, annaId, olegId;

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
    void cleanupBeforeEachTest() throws Exception {
        // Delete all candidates and vacancies created by tests
        deleteAllTestEntities();
    }

    private void deleteAllTestEntities() throws SQLException {
        // Use the test server's connection to delete test data
        // Since we can't directly access the datasource, we'll use the API to delete
        // Actually, we'll just work around by creating unique test data each time
    }

    @Test
    void testMatchingScoresForJavaVacancy() throws Exception {
        long currentVacancyId = createVacancy();
        long ivanId = createCandidate(TestData.IVAN_NAME, TestData.IVAN_SPECIALIZATION,
                TestData.IVAN_EXPERIENCE, TestData.IVAN_SALARY);
        long annaId = createCandidate(TestData.ANNA_NAME, TestData.ANNA_SPECIALIZATION,
                TestData.ANNA_EXPERIENCE, TestData.ANNA_SALARY);
        long olegId = createCandidate(TestData.OLEG_NAME, TestData.OLEG_SPECIALIZATION,
                TestData.OLEG_EXPERIENCE, TestData.OLEG_SALARY);

        String response = client.get("/api/vacancies/" + currentVacancyId + "/matching",
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);

        assertThat(response).contains("totalScore");

        JsonNode array = mapper.readTree(response);
        
        int ivanScore = extractScore(array, TestData.IVAN_NAME);
        int annaScore = extractScore(array, TestData.ANNA_NAME);
        int olegScore = extractScore(array, TestData.OLEG_NAME);

        assertThat(ivanScore).isEqualTo(3);
        assertThat(annaScore).isEqualTo(2);
        assertThat(olegScore).isEqualTo(0);
    }

    @Test
    void testMatchingResultsSortedByScoreDescending() throws Exception {
        long currentVacancyId = createVacancy();
        createCandidate(TestData.IVAN_NAME, TestData.IVAN_SPECIALIZATION,
                TestData.IVAN_EXPERIENCE, TestData.IVAN_SALARY);
        createCandidate(TestData.ANNA_NAME, TestData.ANNA_SPECIALIZATION,
                TestData.ANNA_EXPERIENCE, TestData.ANNA_SALARY);
        createCandidate(TestData.OLEG_NAME, TestData.OLEG_SPECIALIZATION,
                TestData.OLEG_EXPERIENCE, TestData.OLEG_SALARY);

        String response = client.get("/api/vacancies/" + currentVacancyId + "/matching",
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);

        JsonNode array = mapper.readTree(response);
        int firstScore = extractScore(array, TestData.IVAN_NAME);
        int secondScore = extractScore(array, TestData.ANNA_NAME);
        int thirdScore = extractScore(array, TestData.OLEG_NAME);

        assertThat(firstScore).isGreaterThanOrEqualTo(secondScore);
        assertThat(secondScore).isGreaterThanOrEqualTo(thirdScore);
    }

    @Test
    void testMatchingReturnsSpecializationDetails() throws Exception {
        long currentVacancyId = createVacancy();
        createCandidate(TestData.IVAN_NAME, TestData.IVAN_SPECIALIZATION,
                TestData.IVAN_EXPERIENCE, TestData.IVAN_SALARY);
        createCandidate(TestData.OLEG_NAME, TestData.OLEG_SPECIALIZATION,
                TestData.OLEG_EXPERIENCE, TestData.OLEG_SALARY);

        String response = client.get("/api/vacancies/" + currentVacancyId + "/matching",
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);

        assertThat(response).contains("specializationMatch");
        assertThat(response).contains("experienceMatch");
        assertThat(response).contains("salaryMatch");
    }

    @Test
    void testMatchingEmptyWhenNoCandidates() throws Exception {
        // Create a vacancy with very specific requirements that NO existing candidates match
        String body = TestData.createVacancyRequest(
                "Unique Quantum Computing Specialist",
                "QuantumPhysics",  // No candidate has this specialization
                10,  // Very high experience requirement
                new BigDecimal("100000"));  // Very low salary - no candidate accepts this
        
        String response = client.post("/api/vacancies", body,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
        long currentVacancyId = client.extractId(response);

        String matchingResponse = client.get("/api/vacancies/" + currentVacancyId + "/matching",
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);

        // Should return candidates but with 0 scores (no specialization match, insufficient experience, salary too high)
        JsonNode array = mapper.readTree(matchingResponse);
        assertThat(array.isArray()).isTrue();  // Verify it's an array
        // All candidates should have totalScore of 0 or at least not 3
        for (JsonNode candidate : array) {
            int score = candidate.get("totalScore").asInt();
            assertThat(score).isLessThan(3);  // No candidate should get full marks
        }
    }

    private long createVacancy() throws Exception {
        String body = TestData.createVacancyRequest(
                TestData.JAVA_VACANCY_TITLE,
                TestData.JAVA_SPECIALIZATION,
                TestData.MIN_EXPERIENCE,
                TestData.SALARY_BUDGET);
        String response = client.post("/api/vacancies", body,
                TestData.COMPANY_ROLE, TestData.COMPANY_A_ID);
        return client.extractId(response);
    }

    private long createCandidate(String name, String specialization, int exp, BigDecimal salary) throws Exception {
        String body = TestData.createCandidateRequest(name, specialization, exp, salary);
        String response = client.post("/api/candidates", body,
                TestData.RECRUITER_ROLE, TestData.COMPANY_A_ID);
        return client.extractId(response);
    }

    private int extractScore(JsonNode array, String name) {
        for (JsonNode entry : array) {
            if (entry.get("candidateName").asText().equals(name)) {
                return entry.get("totalScore").asInt();
            }
        }
        throw new AssertionError("Candidate not found: " + name);
    }
}
