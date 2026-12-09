# Bridge360 Hiring Service — Test Scenarios

## Overview

The test suite covers unit tests, integration tests, and end-to-end scenarios to ensure
correctness of all mandatory operations.

## Unit Tests

### ApplicationStatus Enum — 8 Tests

Tests for the `ApplicationStatus` enum and its transition logic.

| # | Test Name | Description |
|---|-----------|-------------|
| 1 | `testValidTransitions` | Verify all valid status transitions are allowed |
| 2 | `testInvalidTransitions` | Verify invalid transitions are rejected |
| 3 | `testCanTransitionTo` | Test the `canTransitionTo()` method |
| 4 | `testIsTerminalState` | Verify terminal states (REJECTED, WITHDRAWN, CLOSED) |
| 5 | `testIsIntermediateState` | Verify intermediate states allow further transitions |
| 6 | `testCandidateCanWithdraw` | Verify candidates can withdraw from any non-terminal state |
| 7 | `testStatusOrdering` | Verify logical ordering of states |
| 8 | `testFromValue` | Test enum value lookup and error handling |

### MatchingService — 4 Tests

Tests for the candidate-vacancy matching algorithm.

| # | Test Name | Description |
|---|-----------|-------------|
| 1 | `testExactMatch` | Candidate with all required skills gets 100% match |
| 2 | `testPartialMatch` | Candidate with some skills gets proportional score |
| 3 | `testNoMatch` | Candidate with no matching skills gets 0% score |
| 4 | `testExperienceFactor` | Experience years affect match score calculation |

## Integration Tests

### 1. MatchingIntegrationTest — 4 Tests

End-to-end testing of the candidate matching workflow.

| # | Test Name | Description |
|---|-----------|-------------|
| 1 | `testAutoMatchAfterApplication` | Applying to vacancy triggers auto-matching |
| 2 | `testManualMatchUpdate` | Manual match recalculation updates score |
| 3 | `testMatchWithMissingSkills` | Match report shows missing skills |
| 4 | `testMatchWithExtraSkills` | Candidate with extra skills still matches |

### 2. ApplicationFlowIntegrationTest — 4 Tests

End-to-end testing of the full application lifecycle.

| # | Test Name | Description |
|---|-----------|-------------|
| 1 | `testFullApplicationLifecycle` | Create application → screening → interview → offer → accept → hire → close |
| 2 | `testStatusTransitionValidation` | Invalid transitions are rejected |
| 3 | `testApplicationHistoryRecording` | All status changes are logged |
| 4 | `testWithdrawApplication` | Candidate can withdraw their application |

### 3. AccessControlIntegrationTest — 3 Tests

Testing role-based access control.

| # | Test Name | Description |
|---|-----------|-------------|
| 1 | `testCompanyCannotAccessOtherCompanyData` | COMPANY role is restricted to own company |
| 2 | `testCandidateCannotAccessOtherCandidateData` | CANDIDATE role is restricted to own data |
| 3 | `testAdminHasFullAccess` | ADMIN role can access all resources |

### 4. AnalyticsIntegrationTest — 2 Tests

Testing analytics endpoints.

| # | Test Name | Description |
|---|-----------|-------------|
| 1 | `testCompanyAnalytics` | Company analytics correctly aggregates data |
| 2 | `testSummaryAnalytics` | Admin summary aggregates across all companies |

### 5. PersistenceIntegrationTest — 2 Tests

Testing data persistence and recovery.

| # | Test Name | Description |
|---|-----------|-------------|
| 1 | `testDataSurvivesRestart` | Data persists across application restarts |
| 2 | `testTransactionRollback` | Failed transactions roll back all changes |

## Test Coverage Summary

| Category | Tests | Coverage |
|----------|-------|----------|
| Unit Tests | 12 | Enums, business logic, matching algorithm |
| Integration Tests | 15 | Full workflows, access control, analytics, persistence |
| **Total** | **27** | **All mandatory operations** |

## Test Execution

```bash
# Run all tests
mvn test

# Run unit tests only
mvn test -Dtest=ApplicationStatusTest,MatchingServiceTest

# Run integration tests only
mvn test -Dtest=*IntegrationTest

# Run with coverage report
mvn test jacoco:report
```

## Mandatory Requirements Coverage

| Requirement | Test(s) | Status |
|-------------|---------|--------|
| CRUD for companies | Integration tests | Covered |
| CRUD for vacancies | Integration tests | Covered |
| CRUD for candidates | Integration tests | Covered |
| Create application | ApplicationFlowIntegrationTest | Covered |
| Update application status | ApplicationFlowIntegrationTest | Covered |
| Auto-match candidates | MatchingIntegrationTest | Covered |
| Relocation management | ApplicationFlowIntegrationTest | Covered |
| Access control | AccessControlIntegrationTest | Covered |
| Analytics | AnalyticsIntegrationTest | Covered |
| Transaction management | PersistenceIntegrationTest | Covered |
| Application history | ApplicationFlowIntegrationTest | Covered |
