# ADR-0001: No Framework (Plain Java)

| Field | Value |
|-------|-------|
| Date | 2024-01-15 |
| Status | Accepted |
| Deciders | Development Team |
| Technology Stack | Java 17, JDK HttpServer, JDBC |

## Context

We are building a hiring management service for a hackathon. The team needs to decide whether
to use a framework (Spring Boot, Quarkus, Micronaut) or build with plain Java.

Key constraints:
- Hackathon time limits (limited development time)
- Learning objectives: understand core Java and HTTP fundamentals
- Minimal dependencies preferred
- Simple deployment target (single JAR)

## Decision

We will use **plain Java 17** with the built-in `jdk.httpserver.HttpServer` and **no framework**.

The application will be built using:
- `jdk.httpserver.HttpServer` for HTTP serving
- JDBC for database access (no ORM)
- Jackson for JSON serialization
- Manual dependency wiring (no DI framework)

## Consequences

### Positive
- **Simpler deployment**: Single JAR with no framework overhead
- **Full control**: Complete understanding of request lifecycle
- **Fewer dependencies**: Only essential libraries (Jackson, HikariCP, H2)
- **Learning value**: Deep understanding of HTTP, JDBC, and Java fundamentals
- **Faster startup**: No framework initialization overhead
- **Smaller binary**: Significantly smaller JAR file

### Negative
- **Manual wiring**: No automatic dependency injection; manual object creation
- **No auto-configuration**: Manual setup of database, JSON, and server configuration
- **More boilerplate**: Manual request parsing, response formatting, and error handling
- **No built-in features**: No automatic validation, CORS, or security (must implement manually)
- **Less familiar**: Team members used to Spring may find the approach unconventional

### Mitigations
- Use a clean layered architecture to keep code organized
- Implement helper classes for common operations (JSON parsing, response formatting)
- Use Java records for DTOs to reduce boilerplate
- Write comprehensive tests to compensate for lack of framework safety nets
