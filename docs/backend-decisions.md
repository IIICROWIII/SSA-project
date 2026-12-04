# Backend Decisions — Initial Foundation

## ADR-001: One modular monolith

The backend is a single Spring Boot deployment with package-level feature boundaries. This keeps local setup manageable while preserving room to grow. We are not introducing microservices for the course project.

## ADR-002: Keep domain rules behind ports

The case-management use cases depend on `SurgeryCaseRepository`, an application-owned interface. JPA entities and Spring Data interfaces live in the persistence adapter. Web request/response DTOs live in the API package. The domain model has no Spring or JPA annotations.

## ADR-003: PostgreSQL schema is migration-owned

Flyway creates and changes the schema. Hibernate uses `ddl-auto: validate`; it must not silently mutate the database schema.

## ADR-004: Safety and privacy boundary

The demo stores only synthetic case codes and operational scheduling fields. Do not add patient names, national identifiers, diagnoses, or treatment recommendations. Priority is an explicit input supplied by an authorized clinical user; the application does not determine clinical urgency.

## Current ownership split

- Team Lead: application/domain backend and scheduling logic; owns architecture and integration decisions.
- Business Analyst: workflows, constraints, acceptance criteria, and test traceability.
- UX/UI Designer: wireframes and frontend flows, initially with mock responses.
- Fourth teammate (proposed): PostgreSQL schema/migrations, seed data, and shared environment/integration support. Confirm this role with the teammate before recording it as final.

## Next backend increments

1. Add room, staff, equipment, and availability modules.
2. Add hard-constraint specifications and an explainable candidate proposal use case.
3. Add scheduler approval with a transaction-time conflict recheck.
4. Add audit/outbox records atomically with schedule changes.
5. Add authentication and role authorization before connecting real user identities.
