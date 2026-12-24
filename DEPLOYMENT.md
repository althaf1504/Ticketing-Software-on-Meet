# Deployment notes

The backend is a Spring Boot 3.5 application targeting Java 21 and PostgreSQL.

## Render setup

- Deploy the `backend` directory as a Docker web service.
- Attach a PostgreSQL database in the same region (Singapore is a sensible default for India).
- Set `DB_URL`, `DB_USER`, and `DB_PASSWORD` from the database's internal connection details.
- The service listens on Render's `PORT` (default 8080).
- Health endpoint: `/actuator/health`.

## Security status

This starter is not production-secure yet. It has no authentication/authorization boundary and accepts organization/member IDs in request bodies. Do not use real customer data or expose it as a production workflow until JWT/OAuth2 authentication, tenant isolation, authorization checks, secrets management, and tests are implemented.

## API

- `POST /api/v1/assignments`
- `GET /api/v1/assignments?organizationId=<uuid>`
- `GET /actuator/health`
