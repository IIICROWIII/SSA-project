# G2 Integration Decisions

**Date:** 2026-12-04  
**Purpose:** Record the practical frontend/backend integration baseline from the source review.

## Agreed baseline

1. The frontend HTTP adapter uses `GET/POST /api/v1/ui/cases` and `GET /api/v1/ui/cases/{id}` for the UI-shaped case model. The core case API remains available for backend clients.
2. Proposal generation calls `GET /api/v1/cases/{caseId}/schedule-candidates`. The UI labels these as feasible room slots, not ranked recommendations, because current generation checks only room activity, capabilities, and recorded downtime.
3. Approval calls `POST /api/v1/schedule-assignments` with `{ caseId, roomId, startsAt }`. The backend remains the authority for rechecking the constraints it supports when it commits the assignment.
4. Assignment listing uses `GET /api/v1/assignments?date=YYYY-MM-DD`. Date filtering uses the `Europe/Istanbul` calendar day and returns assignments that overlap that day.
5. The UI adapter exposes the current room-only booking honestly: no team, equipment, or turnover buffer is stored yet. `turnoverEnd` currently equals `end`; the UI renders “No buffer recorded.”
6. The frontend parses the backend's Problem Details fields (`title`, `detail`, `errors`) alongside the draft frontend error format.

## Scope still missing before real-mode end-to-end use

- Authentication and authorization: `/auth/demo-users` and `/auth/login` do not exist. The frontend must not rely on its mock token for server-side access control.
- Cancellation: `/cases/{id}/cancel` does not exist.
- Audit: `/audit` does not exist.
- Scheduling completeness: existing-assignment checks in candidate generation, staff availability/qualification, equipment availability, turnover buffers, and scored ranking are not implemented in the current backend model.
- Live verification: Spring Boot startup, browser CORS, database persistence, validation/conflict responses, and Postman collection execution still need a successful run in an environment with Maven dependencies available.

## Verification boundary

The decisions above are reflected in source and API documentation, but they are not proof of runtime behavior. Keep each integration method `UNVERIFIED` until a real HTTP response is recorded. Do not present the current scheduler as a full staff/equipment optimizer.
