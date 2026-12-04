# Frontend-Backend Integration Matrix

**Project:** SurgiFlow  
**Review date:** 2026-12-04  
**Evidence:** Source inspection only. No successful live request has been captured. `UNVERIFIED` means a matching source route/shape exists but runtime evidence is still missing.

| Frontend method | Request after adapter update | Backend source found | Status | Remaining work |
|---|---|---|---|---|
| `listDemoUsers` | `GET /auth/demo-users` | No auth route/controller found | MISSING | Implement demo-user route or replace the demo login flow. |
| `login` | `POST /auth/login` | No auth route/controller found | MISSING | Implement authentication and token behavior; frontend must not treat a client-side demo token as authorization. |
| `listCases` | `GET /ui/cases` | Frontend-shaped list route exists | UNVERIFIED | Confirm response values and browser CORS with a live request. |
| `getCase` | `GET /ui/cases/{id}` | Frontend-shaped detail route exists | UNVERIFIED | Confirm live response and date/enum mappings. |
| `createCase` | `POST /ui/cases` | Frontend-shaped request/response adapter exists | UNVERIFIED | Confirm live validation and persistence. |
| `cancelCase` | `POST /cases/{id}/cancel` | No cancellation route found | MISSING | Implement lifecycle transition and authorization, or disable cancel in real mode. |
| `generateProposals` | `GET /cases/{id}/schedule-candidates` | Candidate route exists; adapter maps candidates to UI proposals | PARTIAL | Current results are feasibility candidates only. They do not check bookings, staff, equipment, turnover, or rank/score options. |
| `approveProposal` | `POST /schedule-assignments` with `{caseId, roomId, startsAt}` | Booking route rechecks room, case, and downtime conflicts transactionally | PARTIAL | It does not commit staff/equipment choices, turnover, or audit events. |
| `listAssignments` | `GET /assignments?date=...` | New source route returns assignments overlapping the requested Istanbul calendar day | UNVERIFIED | Confirm persistence query, JSON shape, and date boundary behavior at runtime. |
| `getResources` | `GET /resources` | Aggregate route and room/staff/equipment response found | UNVERIFIED | Confirm live payload and frontend enum/field mapping. |
| `listAudit` | `GET /audit?entityId=...` | No audit route/controller found | MISSING | Implement audit persistence/query or remove the real-mode dependency. |

## Source findings

- The frontend HTTP adapter now uses the existing `/ui/cases` compatibility routes.
- Candidate responses are explicitly marked `FEASIBILITY_ONLY`; the UI no longer presents a fabricated ranking score or “best match” label.
- The assignment-list adapter currently fills UI-only fields with explicit placeholders: no turnover buffer, team, or equipment assignment is returned by the backend model.
- Backend validation uses Spring Problem Details. The frontend now reads `title`, `detail`, and `errors` as well as its draft error fields.
- Frontend local dates map to `Europe/Istanbul` at the assignment-list endpoint. Scheduled instants remain ISO date-time values.
- Candidate generation checks active rooms, required capabilities, and recorded downtime. It does not account for existing assignments, staff, equipment, or turnover. Assignment creation rechecks the constraints its current model supports.
- CORS source allows `http://localhost:5173`; a browser request/preflight was not run.

## Current readiness

Source-aligned but still unverified: 5 methods. Partial: 2. Missing: 4. Live READY: 0.

## Evidence paths

`frontend/src/api/httpApi.ts`, `frontend/src/types.ts`, `frontend/API_CONTRACT.md`;  
`backend/src/main/java/edu/istinye/surgiflow/integration/frontend/cases/`;  
`backend/src/main/java/edu/istinye/surgiflow/scheduling/api/`;  
`backend/src/main/java/edu/istinye/surgiflow/scheduling/application/`;  
`backend/src/main/java/edu/istinye/surgiflow/scheduling/infrastructure/persistence/`;  
`backend/src/main/java/edu/istinye/surgiflow/cases/api/ApiExceptionHandler.java`;  
`backend/src/main/java/edu/istinye/surgiflow/shared/WebConfiguration.java`.
