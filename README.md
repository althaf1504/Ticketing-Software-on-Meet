# MeetOps

Meeting-to-execution platform foundation: assign work from meetings, generate recipient tasks, track deadlines, and publish assignment events through a transactional outbox.

## Current implementation

- Java 21 / Spring Boot 3.5 REST API
- PostgreSQL persistence and Flyway migration
- Assignment creation for one or more organization members
- One task per assignment recipient
- Transactional outbox rows for `TASK_ASSIGNED`
- Actuator health endpoint
- Dockerfile for container deployment

## API

- `POST /api/v1/assignments`
- `GET /api/v1/assignments?organizationId=<uuid>`
- `GET /actuator/health`

## Local development

Requires JDK 21, Maven 3.9+, and Docker.

```bash
docker compose -f infrastructure/docker-compose.yml up -d
cd backend
mvn spring-boot:run
```

The API listens on port 8080. Database settings are configurable with `DB_URL`, `DB_USER`, and `DB_PASSWORD`.

## Deployment

See [DEPLOYMENT.md](DEPLOYMENT.md). The Render service should use the Docker runtime and `backend` as its root directory.

## Security and product completeness

This is an early backend foundation, **not a production-ready app**. Authentication and authorization are not implemented; request payloads currently include organization/member identifiers. Do not expose it to real users or customer data until OAuth2/JWT, tenant isolation, server-derived identity, authorization checks, tests, and operational hardening are added.

There is no frontend or completed Zoom integration in this repository yet.
