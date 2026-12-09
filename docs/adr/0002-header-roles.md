# ADR-0002: Header-Based Role Simulation

| Field | Value |
|-------|-------|
| Date | 2024-01-15 |
| Status | Accepted |
| Deciders | Development Team |
| Technology Stack | HTTP Headers, Java 17 |

## Context

The application needs to support multiple user roles (ADMIN, COMPANY, CANDIDATE) with
different access levels. For a hackathon, implementing full authentication (JWT, OAuth,
session-based) would consume disproportionate development time.

Key constraints:
- Hackathon time limits
- No external authentication provider available
- Need to demonstrate role-based access control
- Easy testing and demo requirements

## Decision

We will use **HTTP headers** to simulate user roles and company context:

- `X-Role`: The caller's role (`ADMIN`, `COMPANY`, `CANDIDATE`)
- `X-Company-Id`: The company context (numeric ID)

These headers are read at the module layer and passed to the service layer for access
control decisions.

## Consequences

### Positive
- **Simple implementation**: No authentication infrastructure needed
- **Easy testing**: Any HTTP client can set headers for testing
- **Easy demoing**: curl commands with headers are straightforward
- **No session management**: Stateless design, no cookies or tokens
- **Clear separation**: Access control logic is explicit and testable

### Negative
- **Not production-ready**: Headers can be spoofed; no cryptographic verification
- **No user identity**: Only role simulation, no actual user authentication
- **No session state**: Cannot track logged-in users across requests
- **Security risk**: In production, this approach is insecure

### Mitigations
- Clearly document that this is a hackathon/demo approach
- For production, replace with JWT or OAuth2
- Access control logic is implemented at the service layer, making it easy to swap
  the authentication mechanism later
