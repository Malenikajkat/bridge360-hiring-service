# Bridge360 Hiring Service — Database

## Overview

The application uses **H2** as a file-based relational database. The database file is stored
on disk, ensuring data persistence across application restarts. Connection pooling is managed
by **HikariCP**.

### Configuration

```
JDBC URL: jdbc:h2:file:./data/bridge360;AUTO_SERVER=TRUE
Driver:   org.h2.Driver
Pooling:  HikariCP (default settings)
```

## Schema

### Tables

#### companies

Stores company (employer) information.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Company ID |
| name | VARCHAR(255) | NOT NULL, UNIQUE | Company name |
| industry | VARCHAR(100) | NOT NULL | Industry sector |
| size | VARCHAR(50) | NOT NULL | Company size (e.g., "small", "medium", "large") |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Creation timestamp |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Last update timestamp |

**Indexes:**
- `idx_companies_name` on `name`

---

#### vacancies

Stores job vacancy information posted by companies.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Vacancy ID |
| company_id | BIGINT | NOT NULL, FK → companies.id | Owning company |
| title | VARCHAR(255) | NOT NULL | Job title |
| specialization | VARCHAR(100) | NOT NULL | Job specialization |
| min_experience_years | INT | NOT NULL | Minimum experience years |
| salary_budget_max | DECIMAL(10,2) | NOT NULL | Maximum salary budget |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'open' | Vacancy status |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Creation timestamp |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Last update timestamp |

**Indexes:**
- `idx_vacancies_company_id` on `company_id`
- `idx_vacancies_title` on `title`
- `idx_vacancies_status` on `status`

**Constraints:**
- `chk_vacancy_status`: status must be one of `open`, `closed`

---

#### candidates

Stores candidate (job seeker) information.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Candidate ID |
| name | VARCHAR(255) | NOT NULL | Full name |
| specialization | VARCHAR(100) | NOT NULL | Candidate specialization |
| experience_years | INT | NOT NULL | Years of experience |
| salary_expectation | DECIMAL(10,2) | NULL | Expected salary |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Creation timestamp |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Last update timestamp |

**Indexes:**
- `idx_candidates_name` on `name`
- `idx_candidates_specialization` on `specialization`

---

#### applications

Tracks candidate applications to vacancies.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Application ID |
| vacancy_id | BIGINT | NOT NULL, FK → vacancies.id | Target vacancy |
| candidate_id | BIGINT | NOT NULL, FK → candidates.id | Applying candidate |
| status | VARCHAR(20) | NOT NULL | Application status |
| match_score | DECIMAL(5,2) | NULL | Auto-calculated match score |
| applied_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Application date |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Last update |

**Indexes:**
- `idx_applications_vacancy_id` on `vacancy_id`
- `idx_applications_candidate_id` on `candidate_id`
- `idx_applications_status` on `status`

**Constraints:**
- `chk_application_status`: status must be one of `proposed`, `accepted`, `rejected`, `offer_confirmed`, `started`
- `uq_application_vacancy_candidate`: UNIQUE(`vacancy_id`, `candidate_id`) — one application
  per candidate per vacancy

---

#### application_history

Audit log for application status changes.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | History ID |
| application_id | BIGINT | NOT NULL, FK → applications.id | Related application |
| from_status | VARCHAR(20) | NULL | Previous status |
| to_status | VARCHAR(20) | NOT NULL | New status |
| changed_by | VARCHAR(20) | NOT NULL | Role that made the change |
| changed_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Change timestamp |

**Indexes:**
- `idx_application_history_application_id` on `application_id`
- `idx_application_history_changed_at` on `changed_at`

---

#### relocation_items

Tracks relocation expense items for hired candidates.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Item ID |
| application_id | BIGINT | NOT NULL, FK → applications.id | Related application |
| item_name | VARCHAR(255) | NOT NULL | Item name |
| description | VARCHAR(255) | NOT NULL | Item description |
| amount | DECIMAL(10,2) | NOT NULL | Item cost |
| completed | BOOLEAN | NOT NULL, DEFAULT FALSE | Completion status |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Creation timestamp |

**Indexes:**
- `idx_relocation_application_id` on `application_id`

**Constraints:**
- `chk_relocation_amount`: `amount > 0`

### Foreign Key Relationships

```
companies (1) ────── (N) vacancies
                      │
                      │ (1)
                      │
                      ▼ (N)
                 applications
                      │
                      │ (N)
                      │
candidates (1) ────── (N) ──┘
                      │
                      │ (1)
                      │
                      ▼ (N)
                 application_history

applications (1) ────── (N) relocation_items
```

### Status Transitions

```
Application Status Flow:

  proposed → accepted → offer_confirmed → started
      ↓
  rejected (конечный)
```

### Vacancy Statuses

| Status | Description |
|--------|-------------|
| `open` | Vacancy is open and accepting applications |
| `closed` | Vacancy is closed |

### Seed Data

The database is initialized with 2 seed companies:

1. **Компания Альфа** — Technology industry, medium size (id=1)
2. **Компания Бета** — Data Analytics industry, small size (id=2)
