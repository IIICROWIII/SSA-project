# SurgiFlow Backend

Backend foundation for the operating-room scheduling and resource coordination project.

## Architecture boundary

This is a modular monolith using Clean / Hexagonal Architecture. Feature code is grouped by module (`cases`, then `resources`, `scheduling`, and `audit`). Each module separates its API, application use cases, domain rules, and infrastructure adapters. The domain does not depend on Spring or JPA.

## Current foundation

- Spring Boot REST application and versioned `/api/v1` routes.
- Case intake use case with domain validation and generated synthetic case codes.
- PostgreSQL persistence through a repository port and JPA adapter.
- Flyway schema migration; Hibernate validates rather than creates the schema.
- Actuator health endpoint at `/actuator/health`.
- PostgreSQL local service in `compose.yaml`.

No real patient data belongs in this project. The case code is synthetic and the request stores no patient name, national ID, diagnosis, or treatment information. The requester field is a temporary project identifier; it must be sourced from authenticated identity when the team adds role-based access control.

## Local prerequisites

- JDK 21 or newer supported by the selected Spring Boot release.
- Apache Maven 3.6.3 or newer.
- Docker Desktop (for the local PostgreSQL container).

The current workspace has Java 26 but Maven is not installed, so the application has not yet been built or run here.

## Run locally

1. Start PostgreSQL: `docker compose up -d postgres`
2. Set the four environment variables shown in `.env.example` in your terminal (do not commit real credentials).
3. From this directory, run `mvn spring-boot:run`.
4. Check `http://localhost:8080/actuator/health`.

## Initial API

- `POST /api/v1/cases` — submit a surgery case request.
- `GET /api/v1/cases/{id}` — retrieve a case by its UUID.
- `POST /api/v1/operating-rooms` - register an operating room and its capabilities.
- `GET /api/v1/operating-rooms` - list rooms ordered by room code.
- `GET /api/v1/operating-rooms/{id}` - retrieve a room by its UUID.
- `POST /api/v1/staff-members` and `GET /api/v1/staff-members` - register and list synthetic staff resources by code, role, and capabilities.
- `POST /api/v1/equipment-items` and `GET /api/v1/equipment-items` - register and list equipment by synthetic code, type, and capabilities.
- `POST /api/v1/operating-rooms/{roomId}/unavailability` and `GET /api/v1/operating-rooms/{roomId}/unavailability` - record and list room downtime; overlapping blocks are rejected.
- `GET /api/v1/cases/{caseId}/schedule-candidates` - propose matching room/time slots, with optional `stepMinutes` (default 30) and `maxCandidates` (default 20).
- `POST /api/v1/schedule-assignments` - commit one proposed case/room/time slot after a transactional room and downtime recheck; sets the case status to `SCHEDULED`.

Candidate proposals check active-room state, required room capabilities, and recorded room downtime. Committing a slot locks the case and room, then rechecks room downtime and existing room assignments in one transaction. Staff and equipment assignments and their availability conflicts are the next scheduling increment.

See `docs/api-contract.yaml` for the initial OpenAPI contract and `docs/backend-decisions.md` for current architectural choices and next implementation boundaries.
