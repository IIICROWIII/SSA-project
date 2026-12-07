# Frontend-Backend Integration Matrix

**Project:** SurgiFlow  
**Review date:** 2026-12-04  
**Evidence:** Source inspection, a successful backend package build (`mvn -DskipTests package`; 95 Java source files compiled), and live GET probes. `UNVERIFIED` means the specific method still lacks runtime route evidence.

**Live checks:** `GET /actuator/health` returned HTTP 200 and `status: UP` at 22:21 (Istanbul time). Case list/detail, resources, and all-assignments queries returned HTTP 200. Synthetic case creation returned HTTP 201, candidate generation returned HTTP 200 with 18 slots, assignment commit returned HTTP 201, and `GET /assignments?date=2026-12-11` returned the committed assignment. The case then returned `SCHEDULED`. A CORS preflight for origin `http://localhost:5173`, method `POST`, and header `content-type` returned HTTP 200 with the matching allow-origin/method/header response. These were curl requests; the browser UI itself has not yet been exercised against the API.

| Frontend method | Request after adapter update | Backend source found | Status | Remaining work |
|---|---|---|---|---|
| `listDemoUsers` | `GET /auth/demo-users` | No auth route/controller found | MISSING | Implement demo-user route or replace the demo login flow. |
| `login` | `POST /auth/login` | No auth route/controller found | MISSING | Implement authentication and token behavior; frontend must not treat a client-side demo token as authorization. |
| `listCases` | `GET /ui/cases` | Frontend-shaped list route exists | READY | Live HTTP 200 returned a frontend-shaped case array; CORS preflight for the frontend origin also passed. |
| `getCase` | `GET /ui/cases/{id}` | Frontend-shaped detail route exists | READY | Live HTTP 200 returned expected frontend fields and confirmed the synthetic case changed to `SCHEDULED` after booking. |
| `createCase` | `POST /ui/cases` | Frontend-shaped request/response adapter exists | READY | Live HTTP 201 created a synthetic case with persisted UI details; returned `SUBMITTED` and a generated ID. |
| `cancelCase` | `POST /cases/{id}/cancel` | No cancellation route found | MISSING | Implement lifecycle transition and authorization, or disable cancel in real mode. |
| `generateProposals` | `GET /cases/{id}/schedule-candidates` | Candidate route exists; adapter maps candidates to UI proposals | PARTIAL | Live HTTP 200 returned 18 candidates for the synthetic case. Results check active room, capability, and downtime only; they do not check bookings, staff, equipment, turnover, or ranking. |
| `approveProposal` | `POST /schedule-assignments` with `{caseId, roomId, startsAt}` | Booking route rechecks room, case, and downtime conflicts transactionally | PARTIAL | Live HTTP 201 created a 90-minute room assignment. The flow does not commit staff/equipment choices, turnover, or audit events. |
| `listAssignments` | `GET /assignments?date=...` | New source route returns assignments overlapping the requested Istanbul calendar day | READY | Live HTTP 200 returned the new assignment for `date=2026-12-11` in the expected UI shape. A timezone boundary case is still untested. |
| `getResources` | `GET /resources` | Aggregate route and room/staff/equipment response found | READY | Live HTTP 200 returned rooms, staff, and equipment with the expected fields. |
| `listAudit` | `GET /audit?entityId=...` | No audit route/controller found | MISSING | Implement audit persistence/query or remove the real-mode dependency. |

## Source findings

- The frontend HTTP adapter now uses the existing `/ui/cases` compatibility routes.
- Candidate responses are explicitly marked `FEASIBILITY_ONLY`; the UI no longer presents a fabricated ranking score or “best match” label.
- The assignment-list adapter currently fills UI-only fields with explicit placeholders: no turnover buffer, team, or equipment assignment is returned by the backend model.
- Backend validation uses Spring Problem Details. The frontend now reads `title`, `detail`, and `errors` as well as its draft error fields.
- Frontend local dates map to `Europe/Istanbul` at the assignment-list endpoint. Scheduled instants remain ISO date-time values.
- Candidate generation checks active rooms, required capabilities, and recorded downtime. It does not account for existing assignments, staff, equipment, or turnover. Assignment creation rechecks the constraints its current model supports.
- CORS preflight was verified for `http://localhost:5173`, `POST`, and `content-type`; a full browser request was not run.

## Current readiness

Live READY: 5 (`listCases`, `getCase`, `createCase`, `listAssignments`, `getResources`). Partial: 2. Missing: 4. The 2 partial methods still need a live flow and remain limited by the backend scheduling scope.

## Evidence paths

`frontend/src/api/httpApi.ts`, `frontend/src/types.ts`, `frontend/API_CONTRACT.md`;  
`backend/src/main/java/edu/istinye/surgiflow/integration/frontend/cases/`;  
`backend/src/main/java/edu/istinye/surgiflow/scheduling/api/`;  
`backend/src/main/java/edu/istinye/surgiflow/scheduling/application/`;  
`backend/src/main/java/edu/istinye/surgiflow/scheduling/infrastructure/persistence/`;  
`backend/src/main/java/edu/istinye/surgiflow/cases/api/ApiExceptionHandler.java`;  
`backend/src/main/java/edu/istinye/surgiflow/shared/WebConfiguration.java`.
