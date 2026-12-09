# ADR-0003: JDBC with Manual Transaction Management

| Field | Value |
|-------|-------|
| Date | 2024-01-15 |
| Status | Accepted |
| Deciders | Development Team |
| Technology Stack | JDBC, TransactionTemplate, H2 |

## Context

The application needs reliable database access with transactional consistency. We must decide
between using an ORM (Hibernate/JPA), a query builder (jOOQ), or raw JDBC.

Key constraints:
- No framework (ADR-0001) means no built-in JPA/Hibernate
- Need transactional consistency for multi-step operations (e.g., status change + history log)
- Hackathon time limits favor simpler approach
- Need to understand database operations at a fundamental level

## Decision

We will use **raw JDBC** with a **TransactionTemplate** pattern for transaction management.

The `TransactionManager` class provides a template method that wraps JDBC operations:

```java
public <T> T execute(TransactionCallback<T> callback) {
    Connection conn = dataSource.getConnection();
    try {
        conn.setAutoCommit(false);
        T result = callback.doInTransaction(conn);
        conn.commit();
        return result;
    } catch (Exception e) {
        conn.rollback();
        throw new RuntimeException(e);
    } finally {
        conn.setAutoCommit(true);
        conn.close();
    }
}
```

Repository methods receive a `Connection` parameter and execute SQL directly.

## Consequences

### Positive
- **Full control**: Complete understanding of SQL execution
- **No ORM overhead**: No lazy loading, dirty checking, or N+1 query problems
- **Explicit transactions**: Transaction boundaries are clear and visible
- **Simple dependencies**: Only JDBC driver (H2) and HikariCP
- **Learning value**: Deep understanding of relational database operations
- **Easy debugging**: SQL is visible and can be logged directly

### Negative
- **More boilerplate**: Manual SQL writing, result set mapping, parameter binding
- **No schema migration**: No Flyway/Liquibase integration (manual schema management)
- **Type safety**: No compile-time SQL checking
- **Manual mapping**: RowMapper functions needed for each entity
- **SQL injection risk**: Must use PreparedStatement for all user input

### Mitigations
- Use `PreparedStatement` for all parameterized queries
- Store SQL in `schema.sql` for reproducibility
- Use Java records for clean DTO mapping
- Write integration tests to verify SQL correctness
