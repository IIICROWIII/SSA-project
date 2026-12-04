# SurgiFlow – Frontend ⇄ Backend API contract (draft for gate G2)

Originally proposed by the frontend so both sides could work in parallel. The UI runs against a mock
implementation of this contract (`src/api/mockApi.ts`). The real HTTP adapter now maps some calls to
existing backend routes; see `../docs/Frontend_Backend_Integration_Matrix.md` for the current source
mapping and runtime verification status. Several contract endpoints are still not implemented.

Base URL: `http://localhost:8080/api/v1` · JSON everywhere · Auth: `Authorization: Bearer <token>`

Date-times are **local ISO strings without time zone**: `"2026-12-07T08:30"`. Dates: `"2026-12-07"`.

## Error format (all endpoints)

```json
{ "code": "VALIDATION_FAILED", "message": "Some fields need attention.", "fieldErrors": { "durationMin": "Duration must be a positive number." } }
```

| HTTP | code | When |
|---|---|---|
| 400 | `VALIDATION_FAILED` | Invalid input; `fieldErrors` keyed by request field name |
| 401 | `UNAUTHENTICATED` / `INVALID_LOGIN` | Missing/invalid token, unknown e-mail |
| 403 | `FORBIDDEN` | Role not allowed (checked on the server, not only in the UI) |
| 404 | `NOT_FOUND` | Unknown id |
| 409 | `INVALID_TRANSITION` | Lifecycle rule broken (e.g. cancel a cancelled case) |
| 409 | `STALE_PROPOSAL` | Approval re-check found a conflict (room/staff/equipment taken meanwhile) |

## Endpoints

> This table describes the frontend's target contract. It is not a claim that each endpoint exists.
> The current source-level adapter mappings and known limitations are recorded in the integration matrix.

| Method | Path | Roles | Request | Response |
|---|---|---|---|---|
| GET | `/auth/demo-users` | public | – | `User[]` |
| POST | `/auth/login` | public | `{ "email": string }` | `{ "user": User, "token": string }` |
| GET | `/cases` | any | – | `SurgeryCase[]` |
| GET | `/cases/{id}` | any | – | `SurgeryCase` |
| POST | `/cases` | SURGEON, SCHEDULER | `NewCaseInput` | `SurgeryCase` (status `SUBMITTED`) |
| POST | `/cases/{id}/cancel` | SCHEDULER, SURGEON (own case) | `{ "reason": string }` | `SurgeryCase` |
| POST | `/cases/{id}/proposals` | SCHEDULER | – | `ProposalResult` |
| POST | `/cases/{id}/assignments` | SCHEDULER | `Proposal` (as received) | `Assignment` — must re-check conflicts in the same transaction |
| GET | `/assignments?date=YYYY-MM-DD` | any | – | `Assignment[]` (approved only) |
| GET | `/resources` | any | – | `{ rooms, staff, equipment }` |
| GET | `/audit?entityId=` | any | – | `AuditEvent[]` newest first |

## Shapes

The TypeScript source of truth is `src/types.ts`. Summary:

```ts
User          { id, name, email, role: 'SCHEDULER'|'SURGEON'|'ANESTHESIA'|'NURSE'|'ADMIN', staffId? }
SurgeryCase   { id, code, procedure, surgeonId, requestedById, priority: 'ELECTIVE'|'URGENT'|'EMERGENCY',
                durationMin, requiredCapabilities: Capability[], requiredEquipmentTypes: string[],
                preferredDate, preferredWindow: 'MORNING'|'AFTERNOON'|'ANY',
                status: 'SUBMITTED'|'SCHEDULED'|'CANCELLED'|'COMPLETED', createdAt, notes? }
NewCaseInput  { procedure, surgeonId, priority, durationMin, requiredCapabilities, requiredEquipmentTypes,
                preferredDate, preferredWindow, notes? }
Capability    'GENERAL'|'CARDIAC'|'ORTHO'|'NEURO'|'LAPAROSCOPIC'
OperatingRoom { id, name, capabilities: Capability[], active }
StaffMember   { id, name, role: 'SURGEON'|'ANESTHESIOLOGIST'|'SCRUB_NURSE', qualifications: Capability[], active }
Equipment     { id, name, type, status: 'AVAILABLE'|'MAINTENANCE' }
Assignment    { id, caseId, roomId, start, end, turnoverEnd, staffIds[], equipmentIds[], status: 'APPROVED'|'CANCELLED', version }
Proposal      { id, caseId, roomId, start, end, staffIds[], equipmentIds[], score (0-100), reasons: string[] }
ProposalResult{ caseId, generatedAt, proposals: Proposal[], rejections: { roomId, reason }[] }
AuditEvent    { id, at, actorName, actorRole, action: 'CASE_SUBMITTED'|'ASSIGNMENT_APPROVED'|'CASE_CANCELLED',
                entity: 'CASE'|'ASSIGNMENT'|'AUTH', entityId, summary }
```

## Scheduling rules the UI assumes (same as the architecture plan)

- Operating day 08:00–18:00, candidate slots every 30 min, turnover buffer 30 min after each case.
- Hard rules (never relaxed): room active + has all capabilities; surgeon free; a qualified anesthesiologist
  and scrub nurse free; each required equipment type has a free AVAILABLE item; no overlap incl. turnover.
- Soft scoring (explained in `reasons`): preferred window, early start for urgent/emergency, small idle gap, low room load.
- Max 3 proposals, best per room first. `rejections` explains rooms that produced no option.
