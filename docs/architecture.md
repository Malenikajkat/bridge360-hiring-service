# Bridge360 Hiring Service — Architecture

## Overview

Bridge360 is a plain Java 17 backend application built from scratch without any framework
(Spring, Quarkus, Micronaut, etc.). It uses the built-in `jdk.httpserver.HttpServer` to serve
HTTP requests and manages the full request lifecycle manually.

The application implements a hiring/recruitment management system with the following core
entities:

- **Companies** — employers posting vacancies
- **Vacancies** — job openings
- **Candidates** — job seekers
- **Applications** — candidate applications to vacancies
- **Application History** — status change log
- **Relocation Items** — relocation expense tracking

## Layered Architecture

The application follows a strict layered architecture:

```
HTTP Layer (HttpServer + Module pattern)
        ↓
Module Layer (routing, request parsing, response formatting)
        ↓
API Layer (Business API interfaces and implementations)
        ↓
Service Layer (Business logic, validation, orchestration)
        ↓
Repository Layer (JDBC data access)
        ↓
Database (H2 file-based)
```

### Layer Responsibilities

| Layer | Responsibility |
|-------|---------------|
| **HTTP** | Request reception, response sending, routing via `Module` classes |
| **Module** | Request parsing, parameter extraction, JSON serialization/deserialization |
| **API** | Business API contracts (interfaces) and implementations |
| **Service** | Business rules, validation, cross-entity operations |
| **Repository** | Raw JDBC data access, row mapping, transaction handling |
| **Database** | H2 relational storage with constraints and indexes |

## Technology Stack

| Technology | Purpose |
|------------|---------|
| **Java 17** | Language and runtime |
| **Maven** | Build tool and dependency management |
| **JDK HttpServer** | HTTP server (no external web framework) |
| **H2** | File-based relational database |
| **HikariCP** | Connection pooling |
| **Jackson** | JSON serialization/deserialization |
| **JUnit 5** | Unit and integration testing |
| **Mockito** | Test mocking |
| **JDBC** | Database access (no ORM) |

## Module Pattern for Routing

The application uses a `Module` pattern for organizing routing logic. Each module is
responsible for a specific resource domain and handles all HTTP endpoints related to that
resource.

```
Main.java
  └── registerModules()
        ├── CompanyModule       → /api/companies/*
        ├── VacancyModule       → /api/vacancies/*
        ├── CandidateModule     → /api/candidates/*
        ├── ApplicationModule   → /api/applications/*
        ├── RelocationModule    → /api/relocation/*
        └── AnalyticsModule     → /api/analytics/*
```

Each module:
1. Registers handlers with `HttpServer.createContext(path, handler)`
2. Parses the HTTP method and path
3. Dispatches to the appropriate handler method
4. Returns JSON responses with appropriate HTTP status codes

## Transaction Management

Transactions are managed using a custom `TransactionTemplate` pattern (adapted for plain Java).
The `TransactionManager` class provides a template method that wraps JDBC operations in
transactions:

```java
transactionManager.execute(() -> {
    // All JDBC operations in this block are in a single transaction
    repository.insert(...);
    repository.update(...);
    return result;
});
```

This ensures:
- Atomicity: all operations succeed or all roll back
- Consistency: database constraints are enforced
- Isolation: concurrent transactions don't interfere

## Access Control

The application uses HTTP headers for role-based access control (RBAC):

| Header | Values | Purpose |
|--------|--------|---------|
| `X-Role` | `RECRUITER`, `COMPANY` | Determines the caller's role |
| `X-Company-Id` | Numeric ID | Identifies the company context |

### Access Rules

- **RECRUITER** — full access to all resources
- **COMPANY** — access to own company's data (vacancies, applications)

Access is enforced at the service layer. Each request is validated against the
`X-Role` and `X-Company-Id` headers before processing.

## Project Structure

```
bridge360-hiring-service/
├── src/main/java/ru/bridge360/
│   ├── App.java                     # Application entry point
│   ├── config/
│   │   ├── DatabaseConfig.java      # H2 + HikariCP configuration
│   │   └── TransactionManager.java  # Transaction template
│   ├── http/
│   │   ├── Module.java              # HTTP module base interface
│   │   └── Request.java             # HTTP request wrapper
│   ├── module/
│   │   ├── CompanyModule.java       # Company endpoints
│   │   ├── VacancyModule.java       # Vacancy endpoints
│   │   ├── CandidateModule.java     # Candidate endpoints
│   │   ├── ApplicationModule.java   # Application endpoints
│   │   ├── RelocationModule.java    # Relocation endpoints
│   │   └── AnalyticsModule.java     # Analytics endpoints
│   ├── api/
│   │   ├── CompanyApi.java          # Company API implementation
│   │   ├── VacancyApi.java          # Vacancy API implementation
│   │   ├── CandidateApi.java        # Candidate API implementation
│   │   ├── ApplicationApi.java      # Application API implementation
│   │   └── RelocationApi.java       # Relocation API implementation
│   ├── service/
│   │   ├── CompanyService.java      # Company business logic
│   │   ├── VacancyService.java      # Vacancy business logic
│   │   ├── CandidateService.java    # Candidate business logic
│   │   ├── ApplicationService.java  # Application business logic
│   │   ├── MatchingService.java     # Candidate-vacancy matching
│   │   └── RelocationService.java   # Relocation business logic
│   ├── repository/
│   │   ├── CompanyRepository.java   # Company data access
│   │   ├── VacancyRepository.java   # Vacancy data access
│   │   ├── CandidateRepository.java # Candidate data access
│   │   ├── ApplicationRepository.java # Application data access
│   │   └── RelocationRepository.java # Relocation data access
│   ├── domain/
│   │   ├── Company.java             # Company entity
│   │   ├── Vacancy.java             # Vacancy entity
│   │   ├── Candidate.java           # Candidate entity
│   │   ├── Application.java         # Application entity
│   │   ├── ApplicationHistory.java  # History entity
│   │   ├── RelocationItem.java      # Relocation item entity
│   │   └── ApplicationStatus.java   # Status enum
│   ├── dto/
│   │   ├── CompanyDto.java          # Company DTO
│   │   ├── VacancyDto.java          # Vacancy DTO
│   │   ├── CandidateDto.java        # Candidate DTO
│   │   └── ApplicationDto.java      # Application DTO
│   ├── db/
│   │   └── SchemaInitializer.java   # Schema initialization
│   └── common/
│       └── ErrorResponse.java       # Error response model
├── src/main/resources/
│   └── schema.sql                   # Database schema
├── src/test/java/ru/bridge360/      # Test classes
└── pom.xml                          # Maven configuration
```
