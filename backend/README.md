# SurgiFlow Backend

Spring Boot backend for operating-room scheduling and resource coordination.

## Architecture

This is a modular monolith using Clean / Hexagonal Architecture. Feature code is grouped by module (`cases`, `resources`, `scheduling`, `identity`, and `audit`) with API, application, domain, and persistence layers. PostgreSQL is managed through Flyway migrations; Hibernate validates the schema.

## Implemented

- Case intake and case lifecycle, including cancellation with a required reason.
- Persistent users and roles; initial admin bootstrap; BCrypt password hashes; expiring, revocable bearer sessions.
- Server-side role and case-scope checks for protected API routes.
- Persistent audit records for authentication, account creation, case submission/cancellation, scheduling, and denied access.
- Scheduling proposals that check room capability/activity, downtime, existing room bookings and turnover, a qualified surgeon, anesthesiologist and nurse, staff and equipment conflicts, and requested equipment. Approval locks selected resource records and rechecks conflicts transactionally.
- PostgreSQL local service in `compose.yaml` and Actuator health endpoint.

The scheduling model does not yet include staff shift calendars, leave, or working-hour rules. Staff records and assignments must use synthetic data only; do not enter patient-identifiable or clinical details.

## Local prerequisites and run

- JDK 21 or newer supported by the selected Spring Boot release.
- Apache Maven.
- Docker Desktop for local PostgreSQL.

1. Start PostgreSQL: `docker compose up -d postgres`.
2. Set the environment variables from `.env.example`; do not commit credentials.
3. From this directory run `mvn spring-boot:run`.
4. Open `http://localhost:8080/actuator/health`.
5. Open the frontend. On a fresh database the login screen guides you through one-time administrator setup. Then create named accounts under **User accounts**.

## Authentication and accounts

`GET /api/v1/auth/bootstrap-state` reports whether an administrator must be initialized. `POST /api/v1/auth/bootstrap` accepts `{name,email,password}` and succeeds only while there are no users. Passwords must have at least 12 characters with uppercase/lowercase letters, a number, and a symbol. `POST /api/v1/auth/login` accepts `{email,password}`. The response includes an eight-hour bearer token; only the hash of the token is stored. `POST /api/v1/auth/logout` revokes it. `GET` and `POST /api/v1/auth/users` are administrator-only; account creation accepts `{name,email,password,role,staffId?}`.

Run Flyway migrations `V7` through `V11` by starting the updated backend against the existing project database. Existing demo data remains, but API requests now require a signed-in account.
