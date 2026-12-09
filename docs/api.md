# Bridge360 Hiring Service — API Reference

## Authentication

The application uses HTTP headers for role-based access control. No token or password is required
for the hackathon version.

### Required Headers

| Header | Values | Description |
|--------|--------|-------------|
| `X-Role` | `RECRUITER`, `COMPANY` | Caller's role |
| `X-Company-Id` | Numeric ID | Company context (required for COMPANY role) |

### Example Request

```bash
curl -X POST http://localhost:8080/api/companies \
  -H "Content-Type: application/json" \
  -H "X-Role: RECRUITER" \
  -d '{"name": "Компания Альфа", "industry": "Technology", "size": "medium"}'
```

## Endpoints

### 1. Create Company

- **Method:** `POST`
- **Path:** `/api/companies`
- **Auth:** `X-Role: RECRUITER`
- **Request Body:**
```json
{
  "name": "Компания Альфа",
  "industry": "Technology",
  "size": "medium"
}
```
- **Response 201:**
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

### 2. Get Company by ID

- **Method:** `GET`
- **Path:** `/api/companies/{id}`
- **Auth:** Any role
- **Response 200:**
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

### 3. Create Vacancy

- **Method:** `POST`
- **Path:** `/api/vacancies`
- **Auth:** `X-Role: COMPANY`, `X-Company-Id: <company_id>`
- **Request Body:**
```json
{
  "title": "Senior Java Developer",
  "specialization": "Java",
  "minExperienceYears": 3,
  "salaryBudgetMax": 200000
}
```
- **Response 201:**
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

### 4. Get Vacancy by ID

- **Method:** `GET`
- **Path:** `/api/vacancies/{id}`
- **Auth:** Any role
- **Response 200:** Vacancy object (same as above)

---

### 5. List Vacancies by Company

- **Method:** `GET`
- **Path:** `/api/vacancies/company/{companyId}`
- **Auth:** `X-Role: COMPANY` (own company) or `RECRUITER`
- **Response 200:**
```json
[
  {
    "id": 1,
    "companyId": 1,
    "title": "Senior Java Developer",
    "specialization": "Java",
    "status": "open",
    ...
  }
]
```

---

### 6. Create Candidate

- **Method:** `POST`
- **Path:** `/api/candidates`
- **Auth:** `X-Role: RECRUITER` or `COMPANY`
- **Request Body:**
```json
{
  "name": "Иван Петров",
  "specialization": "Java",
  "experienceYears": 5,
  "salaryExpectation": 180000
}
```
- **Response 201:**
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

### 7. Get Candidate by ID

- **Method:** `GET`
- **Path:** `/api/candidates/{id}`
- **Auth:** Any role
- **Response 200:** Candidate object (same as above)

---

### 8. Apply to Vacancy (Propose Candidate)

- **Method:** `POST`
- **Path:** `/api/applications`
- **Auth:** `X-Role: RECRUITER` or `COMPANY`
- **Request Body:**
```json
{
  "vacancyId": 1,
  "candidateId": 1
}
```
- **Response 201:**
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

### 9. Get Application by ID

- **Method:** `GET`
- **Path:** `/api/applications/{id}`
- **Auth:** Any role (with access control)
- **Response 200:** Application object (same as above)

---

### 10. List Applications by Vacancy

- **Method:** `GET`
- **Path:** `/api/applications/vacancy/{vacancyId}`
- **Auth:** `X-Role: COMPANY` (own vacancy) or `RECRUITER`
- **Response 200:**
```json
[
  {
    "id": 1,
    "vacancyId": 1,
    "candidateId": 1,
    "status": "proposed",
    "matchScore": 85.50,
    ...
  }
]
```

---

### 11. Make Decision on Application

- **Method:** `POST`
- **Path:** `/api/applications/{id}/decision`
- **Auth:** `X-Role: COMPANY` (own vacancy) or `RECRUITER`
- **Request Body:**
```json
{
  "decision": "accepted"
}
```
or
```json
{
  "decision": "rejected"
}
```
- **Response 200:**
```json
{
  "id": 1,
  "vacancyId": 1,
  "candidateId": 1,
  "status": "accepted",
  "matchScore": 85.50,
  "appliedAt": "2024-01-15T13:00:00",
  "updatedAt": "2024-01-15T14:00:00"
}
```

---

### 12. Confirm Offer

- **Method:** `POST`
- **Path:** `/api/applications/{id}/offer-confirm`
- **Auth:** `X-Role: COMPANY` (own vacancy) or `RECRUITER`
- **Response 200:**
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

### 13. Mark as Started

- **Method:** `POST`
- **Path:** `/api/applications/{id}/started`
- **Auth:** `X-Role: COMPANY` (own vacancy) or `RECRUITER`
- **Response 200:**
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

### 14. Get Matching Candidates for Vacancy

- **Method:** `GET`
- **Path:** `/api/vacancies/{id}/matching`
- **Auth:** `X-Role: COMPANY` (own vacancy) or `RECRUITER`
- **Response 200:**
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

### 15. Export Vacancy Applications as CSV

- **Method:** `GET`
- **Path:** `/api/vacancies/{id}/export-csv`
- **Auth:** `X-Role: COMPANY` (own vacancy) or `RECRUITER`
- **Response 200:** CSV text content

---

### 16. Get Relocation Items by Application

- **Method:** `GET`
- **Path:** `/api/applications/{applicationId}/relocation`
- **Auth:** `X-Role: COMPANY` (own application) or `RECRUITER`
- **Response 200:**
```json
[
  {
    "id": 1,
    "applicationId": 1,
    "description": "Flight ticket",
    "amount": 500.00,
    "completed": false
  }
]
```

---

### 17. Complete Relocation Item

- **Method:** `POST`
- **Path:** `/api/applications/{applicationId}/relocation/{itemName}/complete`
- **Auth:** `X-Role: COMPANY` or `RECRUITER`
- **Response 200:**
```json
{
  "id": 1,
  "applicationId": 1,
  "description": "Flight ticket",
  "amount": 500.00,
  "completed": true
}
```

---

### 18. Get Company Analytics

- **Method:** `GET`
- **Path:** `/api/analytics`
- **Auth:** `X-Role: COMPANY` (own company) or `RECRUITER`
- **Response 200:**
```json
{
  "companyId": 1,
  "totalVacancies": 3,
  "activeVacancies": 2,
  "totalApplications": 15,
  "applicationsByStatus": {
    "proposed": 5,
    "accepted": 3,
    "rejected": 2,
    "offer_confirmed": 1,
    "started": 2
  },
  "averageMatchScore": 72.50
}
```

---

### 19. Get Per-Vacancy Analytics

- **Method:** `GET`
- **Path:** `/api/analytics/per-vacancy`
- **Auth:** `X-Role: COMPANY` (own company) or `RECRUITER`
- **Response 200:**
```json
[
  {
    "vacancyId": 1,
    "title": "Senior Java Developer",
    "totalApplications": 10,
    "applicationsByStatus": {
      "proposed": 5,
      "accepted": 3,
      "rejected": 2
    },
    "averageMatchScore": 75.00
  }
]
```

---

### 20. Get Application History

- **Method:** `GET`
- **Path:** `/api/applications/{id}/history`
- **Auth:** Any role (with access control)
- **Response 200:**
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
  }
]
```

---

### 21. Close Vacancy

- **Method:** `POST`
- **Path:** `/api/vacancies/{id}/close`
- **Auth:** `X-Role: COMPANY` (own vacancy) or `RECRUITER`
- **Response 200:**
```json
{
  "id": 1,
  "companyId": 1,
  "title": "Senior Java Developer",
  "status": "closed",
  "updatedAt": "2024-01-15T17:00:00"
}
```

## Error Responses

All errors follow a consistent format:

```json
{
  "timestamp": "2024-01-15T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Detailed error message",
  "path": "/api/applications"
}
```

### HTTP Status Codes

| Code | Name | Description |
|------|------|-------------|
| 400 | Bad Request | Invalid input, validation error, or invalid status transition |
| 403 | Forbidden | Insufficient permissions (wrong role or company) |
| 404 | Not Found | Resource not found |
| 409 | Conflict | Duplicate resource (e.g., candidate already applied) |
| 500 | Internal Server Error | Unexpected server error |

## Application Status Transitions

```
proposed → accepted → offer_confirmed → started
    ↓
rejected (конечный)
```

### Valid Transitions

| From | To | Allowed By |
|------|-----|------------|
| proposed | accepted | COMPANY, RECRUITER |
| proposed | rejected | COMPANY, RECRUITER |
| accepted | offer_confirmed | COMPANY, RECRUITER |
| offer_confirmed | started | COMPANY, RECRUITER |

## Vacancy Statuses

| Status | Description |
|--------|-------------|
| `open` | Vacancy is open and accepting applications |
| `closed` | Vacancy is closed |
