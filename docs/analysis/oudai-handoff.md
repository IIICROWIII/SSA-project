# API verification handoff for Oudai

Use the [acceptance and traceability matrix](traceability-matrix.md) to select business outcomes for your existing API verification. Oudai owns the API test scenarios, execution, Postman assets and result records. Abdülaziz owns the expected business behavior, rules and requirement links. KROW owns the confirmed API and domain decisions.

## Expected outcomes to carry into verification

| Area | Business behavior and evidence expected | Criteria |
|---|---|---|
| Rooms | A room must be active, match all required capabilities, and have a free effective occupancy interval including required buffers. Verify exclusion reasons and the agreed timing boundary. | AC-02, AC-03, AC-11 |
| Staff | An eligible available team covers the required roles and qualifications; a shared person cannot overlap across bookings in different rooms. Confirm the responsible surgeon’s eligibility policy and real availability windows. | AC-03, AC-09, AC-21 |
| Equipment | Each required type is satisfied by a suitable available item. Maintenance, conflicting allocation or lack of suitable stock excludes the option. Verify resource availability after a supported update. | AC-03, AC-10, AC-21 |
| Cases | Valid submission returns stored request data and an attributable history. Invalid fields leave no case. Clinical priority uses the agreed authority. Cancellation respects actor, ownership, state and reason and releases active capacity. Confirm which updates ship. | AC-01, AC-06, AC-13, AC-14, AC-19, AC-22 |
| Schedule proposals | Only eligible cases can be scheduled. Proposals include feasible options, ordered with reasons; an empty feasible set has explanations and creates no booking. Keep missing/ineligible errors distinct from a successful evaluation with zero options. | AC-02, AC-04, AC-15, AC-29 |
| Bookings and conflicts | A successful choice produces one committed active assignment, updated case and audit/event evidence. A stale or infeasible choice leaves no new booking. Conflicting approvals cannot both commit. Inspect persistence separately from returned responses. | AC-03, AC-05, AC-12, AC-16, AC-17, AC-25, AC-30 |
| Authorization | Apply the agreed roles to writes and reads. Missing/invalid session denies protected access. Non-scheduler approval is denied, and safe denial evidence is recorded. Confirm registry and audit read scopes against the browser routes. | AC-08, AC-18, AC-20, AC-24 |
| Readiness, reports and delivery | Confirm which planned features ship. Check readiness before room release, reconcile approved reporting calculations and verify retry only when relevant components are available. | AC-07, AC-23, AC-26 |

## Source review and execution boundary

At the [reviewed revision](README.md#surgiflow-business-analysis), the [initial OpenAPI](../api-contract.yaml) and [backend guide](../../backend/README.md) describe case submission/detail, room/staff/equipment registration and reads, room downtime, room/time candidates and a room booking write. The [contract comparison](feature-coverage.md#frontend-and-backend-contract-differences) also records UI adapter paths observed in controllers. Source inspection identifies paths for Oudai to verify in a seeded test environment. No current live results or integration verdicts were collected in this review.

- Start with input validation, registry registration/read-back, room downtime and candidate exclusions for the implemented checks. When testing candidate results, record the current limitation that existing assignments are checked at booking, while staff, equipment and derived buffers are outside the server candidate path.
- Verify the room-only booking transaction separately, including same-room conflicts, a newly unavailable room, persisted state and concurrency. Record partial coverage against full booking criteria. Keep cross-room staff/equipment conflicts, proposal provenance, permissions, auditing, outbox and board reads open until the corresponding functionality exists.
- Keep case cancellation and modification, resource edits beyond current registration and room blocks, staff/equipment availability windows, and explicit readiness and release open. Use the matrix’s expected outcomes when each agreed operation becomes available.
- Confirm G2 with KROW before judging route, status or DTO mismatches. In particular, align the case adapters, candidate and booking paths, error payloads, priority, timestamps and published schedule reads. Keep API results separate from mock/browser observations.

## Record results and close the remaining criteria

1. Record the backend revision, approved OpenAPI, seed version, test environment, date and roles. Resolve [open contract and domain decisions](feature-coverage.md#decisions-for-krow) with KROW. Capture authoritative case, assignment, audit and event evidence for relevant checks as features land. Keep race and transaction failure results distinct from sequential stale cases.
2. Attach your scenario and execution evidence to the matching AC rows. Record criterion, scenario/result ID, revision, environment/date, expected result, actual result, verdict, and link to sanitized evidence. Record approved scope decisions for deferred operations.
3. Share discrepancies with Abdülaziz for traceability updates and with KROW for domain or contract decisions. With the integrated app, Abed and Abdülaziz review keyboard flow, error and empty states, and demo privacy. KROW coordinates checks of the technical boundaries, health response and planned diagnostic evidence. The team repeats a clean seeded setup and reconciles actual evidence before release sign-off.

The local preliminary package reports 12 historical in-process mock passes against `81a0f6a47dea7e93f43286491ae7d5e0bc41e7e6`. Review of current sources confirms the important limits of those observations. The stale check was sequential, the denial assertion did not establish audit logging, and the mock recheck covers overlaps rather than full approval integrity. These observations inform the acceptance matrix. The suite and logs remain in the original local folder.
