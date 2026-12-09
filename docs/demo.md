# Bridge360 Hiring Service — Demo Guide

## Prerequisites

- **Java 17** or higher
- **Maven 3.8+**
- **curl** (or any HTTP client)

## Build and Run

```bash
# Navigate to project directory
cd C:/Users/malen/IdeaProjects/bridge360-hiring-service

# Clean and build
mvn clean package -DskipTests

# Run the application
java -jar target/bridge360-1.0.0.jar

# Alternative: run from source
mvn exec:java -Dexec.mainClass="ru.bridge360.App"
```

The server starts on `http://localhost:8080`.

## Demo Sequence

### Step 1: Create a Company

Create the first company (Компания Альфа):

```bash
curl -X POST http://localhost:8080/api/companies \
  -H "Content-Type: application/json" \
  -H "X-Role: RECRUITER" \
  -d '{
    "name": "Компания Альфа",
    "industry": "Technology",
    "size": "medium"
  }'
```

**Expected Output (201 Created):**
```json
{
  "id": 1,
  "name": "Компания Альфа",
  "industry": "Technology",
  "size": "medium",
  "createdAt": "2024-01-15T10:00:00",
  "updatedAt": "2024-01-15T10:00:00"
}
```

---

### Step 2: Create a Vacancy

Create a vacancy under Компания Альфа:

```bash
curl -X POST http://localhost:8080/api/vacancies \
  -H "Content-Type: application/json" \
  -H "X-Role: COMPANY" \
  -H "X-Company-Id: 1" \
  -d '{
    "title": "Senior Java Developer",
    "specialization": "Java",
    "minExperienceYears": 3,
    "salaryBudgetMax": 200000
  }'
```

**Expected Output (201 Created):**
```json
{
  "id": 1,
  "companyId": 1,
  "title": "Senior Java Developer",
  "specialization": "Java",
  "minExperienceYears": 3,
  "salaryBudgetMax": 200000.00,
  "status": "open",
  "createdAt": "2024-01-15T11:00:00",
  "updatedAt": "2024-01-15T11:00:00"
}
```

---

### Step 3: Create a Candidate

Register a candidate (Иван Петров):

```bash
curl -X POST http://localhost:8080/api/candidates \
  -H "Content-Type: application/json" \
  -H "X-Role: RECRUITER" \
  -d '{
    "name": "Иван Петров",
    "specialization": "Java",
    "experienceYears": 5,
    "salaryExpectation": 180000
  }'
```

**Expected Output (201 Created):**
```json
{
  "id": 1,
  "name": "Иван Петров",
  "specialization": "Java",
  "experienceYears": 5,
  "salaryExpectation": 180000.00,
  "createdAt": "2024-01-15T12:00:00",
  "updatedAt": "2024-01-15T12:00:00"
}
```

---

### Step 4: Propose Candidate to Vacancy

The recruiter proposes Иван Петров for the Senior Java Developer position:

```bash
curl -X POST http://localhost:8080/api/applications \
  -H "Content-Type: application/json" \
  -H "X-Role: RECRUITER" \
  -d '{
    "vacancyId": 1,
    "candidateId": 1
  }'
```

**Expected Output (201 Created):**
```json
{
  "id": 1,
  "vacancyId": 1,
  "candidateId": 1,
  "status": "proposed",
  "matchScore": null,
  "appliedAt": "2024-01-15T13:00:00",
  "updatedAt": "2024-01-15T13:00:00"
}
```

---

### Step 5: Get Matching Candidates

The company reviews matching candidates for the vacancy:

```bash
curl http://localhost:8080/api/vacancies/1/matching \
  -H "X-Role: COMPANY" \
  -H "X-Company-Id: 1"
```

**Expected Output (200 OK):**
```json
[
  {
    "candidateId": 1,
    "candidateName": "Иван Петров",
    "matchScore": 85.50,
    "matchedSkills": ["Java", "Spring", "SQL"],
    "missingSkills": ["Docker"]
  }
]
```

---

### Step 6: Accept the Application

Company accepts the proposed candidate:

```bash
curl -X POST http://localhost:8080/api/applications/1/decision \
  -H "Content-Type: application/json" \
  -H "X-Role: COMPANY" \
  -H "X-Company-Id: 1" \
  -d '{"decision": "accepted"}'
```

**Expected Output (200 OK):**
```json
{
  "id": 1,
  "vacancyId": 1,
  "candidateId": 1,
  "status": "accepted",
  "matchScore": 85.50,
  "updatedAt": "2024-01-15T14:00:00"
}
```

---

### Step 7: Confirm Offer

Company confirms the offer:

```bash
curl -X POST http://localhost:8080/api/applications/1/offer-confirm \
  -H "Content-Type: application/json" \
  -H "X-Role: COMPANY" \
  -H "X-Company-Id: 1"
```

**Expected Output (200 OK):**
```json
{
  "id": 1,
  "vacancyId": 1,
  "candidateId": 1,
  "status": "offer_confirmed",
  "matchScore": 85.50,
  "updatedAt": "2024-01-15T15:00:00"
}
```

---

### Step 8: Mark as Started

Candidate has started working:

```bash
curl -X POST http://localhost:8080/api/applications/1/started \
  -H "Content-Type: application/json" \
  -H "X-Role: COMPANY" \
  -H "X-Company-Id: 1"
```

**Expected Output (200 OK):**
```json
{
  "id": 1,
  "vacancyId": 1,
  "candidateId": 1,
  "status": "started",
  "matchScore": 85.50,
  "updatedAt": "2024-01-15T16:00:00"
}
```

---

### Step 9: Check Application History

Review the full history of status changes:

```bash
curl http://localhost:8080/api/applications/1/history
```

**Expected Output (200 OK):**
```json
[
  {
    "id": 1,
    "applicationId": 1,
    "fromStatus": null,
    "toStatus": "proposed",
    "changedBy": "RECRUITER",
    "changedAt": "2024-01-15T13:00:00"
  },
  {
    "id": 2,
    "applicationId": 1,
    "fromStatus": "proposed",
    "toStatus": "accepted",
    "changedBy": "COMPANY",
    "changedAt": "2024-01-15T14:00:00"
  },
  {
    "id": 3,
    "applicationId": 1,
    "fromStatus": "accepted",
    "toStatus": "offer_confirmed",
    "changedBy": "COMPANY",
    "changedAt": "2024-01-15T15:00:00"
  },
  {
    "id": 4,
    "applicationId": 1,
    "fromStatus": "offer_confirmed",
    "toStatus": "started",
    "changedBy": "COMPANY",
    "changedAt": "2024-01-15T16:00:00"
  }
]
```

---

### Step 10: Close Vacancy

Finalize the hiring process by closing the vacancy:

```bash
curl -X POST http://localhost:8080/api/vacancies/1/close \
  -H "Content-Type: application/json" \
  -H "X-Role: COMPANY" \
  -H "X-Company-Id: 1"
```

**Expected Output (200 OK):**
```json
{
  "id": 1,
  "companyId": 1,
  "title": "Senior Java Developer",
  "status": "closed",
  "updatedAt": "2024-01-15T17:00:00"
}
```

---

### Step 11: View Analytics

Check company analytics:

```bash
curl http://localhost:8080/api/analytics \
  -H "X-Role: COMPANY" \
  -H "X-Company-Id: 1"
```

**Expected Output (200 OK):**
```json
{
  "companyId": 1,
  "totalVacancies": 1,
  "activeVacancies": 0,
  "totalApplications": 1,
  "applicationsByStatus": {
    "started": 1
  },
  "averageMatchScore": 85.50
}
```

---

### Step 12: Per-Vacancy Analytics

```bash
curl http://localhost:8080/api/analytics/per-vacancy \
  -H "X-Role: COMPANY" \
  -H "X-Company-Id: 1"
```

**Expected Output (200 OK):**
```json
[
  {
    "vacancyId": 1,
    "title": "Senior Java Developer",
    "totalApplications": 1,
    "applicationsByStatus": {
      "started": 1
    },
    "averageMatchScore": 85.50
  }
]
```

---

### Step 13: Export CSV

Export applications for a vacancy as CSV:

```bash
curl http://localhost:8080/api/vacancies/1/export-csv \
  -H "X-Role: COMPANY" \
  -H "X-Company-Id: 1"
```

**Expected Output (200 OK):**
```csv
id,vacancyId,candidateId,status,matchScore,appliedAt
1,1,1,started,85.50,2024-01-15T13:00:00
```

## Quick Demo Script

For a fast demo, use this sequence of commands:

```bash
#!/bin/bash
BASE="http://localhost:8080"

# 1. Create company
curl -s -X POST $BASE/api/companies \
  -H "Content-Type: application/json" -H "X-Role: RECRUITER" \
  -d '{"name":"Компания Альфа","industry":"Technology","size":"medium"}'

# 2. Create vacancy
curl -s -X POST $BASE/api/vacancies \
  -H "Content-Type: application/json" -H "X-Role: COMPANY" -H "X-Company-Id: 1" \
  -d '{"title":"Java Dev","specialization":"Java","minExperienceYears":3,"salaryBudgetMax":200000}'

# 3. Create candidate
curl -s -X POST $BASE/api/candidates \
  -H "Content-Type: application/json" -H "X-Role: RECRUITER" \
  -d '{"name":"Иван Петров","specialization":"Java","experienceYears":5,"salaryExpectation":180000}'

# 4. Propose candidate
curl -s -X POST $BASE/api/applications \
  -H "Content-Type: application/json" -H "X-Role: RECRUITER" \
  -d '{"vacancyId":1,"candidateId":1}'

# 5. Get matching
curl -s $BASE/api/vacancies/1/matching \
  -H "X-Role: COMPANY" -H "X-Company-Id: 1"

# 6. Accept
curl -s -X POST $BASE/api/applications/1/decision \
  -H "Content-Type: application/json" -H "X-Role: COMPANY" -H "X-Company-Id: 1" \
  -d '{"decision":"accepted"}'

# 7. Confirm offer
curl -s -X POST $BASE/api/applications/1/offer-confirm \
  -H "Content-Type: application/json" -H "X-Role: COMPANY" -H "X-Company-Id: 1"

# 8. Mark as started
curl -s -X POST $BASE/api/applications/1/started \
  -H "Content-Type: application/json" -H "X-Role: COMPANY" -H "X-Company-Id: 1"

# 9. Close vacancy
curl -s -X POST $BASE/api/vacancies/1/close \
  -H "Content-Type: application/json" -H "X-Role: COMPANY" -H "X-Company-Id: 1"

# 10. View history
curl -s $BASE/api/applications/1/history

# 11. View analytics
curl -s $BASE/api/analytics \
  -H "X-Role: COMPANY" -H "X-Company-Id: 1"

# 12. Per-vacancy analytics
curl -s $BASE/api/analytics/per-vacancy \
  -H "X-Role: COMPANY" -H "X-Company-Id: 1"
```
