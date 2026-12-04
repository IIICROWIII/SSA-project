# Problem, scope and requirements

## 5.2 Problem Definition, Scope and Stakeholders

### Problem and objectives

An operating-room slot is usable only when a suitable room, qualified and available staff, and required equipment can all support a case for its scheduled duration. Preparation and turnover also occupy room time. If bookings use incomplete resource information, or availability changes between proposal and approval, the schedule can contain a conflict or an unsuitable assignment. This is the project problem derived from the design brief. Its frequency and operational cost have not been measured.

SurgiFlow is a decision-support system that will:

1. Capture complete surgery requests with a synthetic case identifier, an authorized priority, and resource needs.
2. Use room, staff, equipment and availability data to exclude infeasible slots and explain why they were excluded.
3. Rank feasible alternatives by scheduling preferences and let a scheduler explicitly choose one.
4. Verify the choice against current conditions at approval, enforce turnover and avoid double allocation.
5. Make approved assignments visible and preserve an attributable history of changes.

### Scope

| Boundary | Included |
|---|---|
| Recommended MVP | Case intake, resource registry, candidate generation, hard-conflict prevention, explainable ranking, scheduler approval, turnover buffers, role checks, audit history (PLAN Recommended MVP Boundary). |
| Acceptance and release decisions | PLAN §13 also marks cancellation or modification with a recorded change as Must. Resource maintenance and availability windows are planned. The exact edit and readiness permissions, lifecycle and release decisions remain open. |
| Planned capabilities | Explicit turnover/readiness records, operational dashboards and exception summaries, notification delivery and retry. The selected architecture includes the atomic event write at booking. Notification polish and dashboards follow reliable core flows. |
| Outside the project boundary | Diagnosis, treatment recommendations, automatic inference of clinical urgency, replacing clinician judgment, real patient records, and a full hospital information system. |

### Stakeholder analysis

| Stakeholder | Need and impact | Involvement or authority supported by the sources |
|---|---|---|
| OR scheduler | Feasible choices, clear reasons and a dependable board. Conflicts directly affect the scheduler’s work. | Primary operator for proposal generation and approval (PLAN §§5–6). Draft API also allows submission and cancellation. |
| Surgeon | Accurate case intake, an appropriate allocation and visibility into changes. | Provides clinical request details and, when authorized, priority. Draft API allows submission and own-case cancellation. |
| Anesthesia team | Visible assignments and consideration of qualifications and availability. | A user group in PLAN §1. The draft grants general authenticated reads. No specific write permission is established. |
| Nursing staff | Visibility into room allocation and the time blocked for turnover. | A user group in PLAN §1. The role that records readiness remains open. |
| Department administrator | Operational visibility, utilization and accountable changes. | A user group in PLAN §1. The frontend grants access to the Resources screen. Edit rights and report entitlements remain open. |

The team lead validates policy at G1–G3. The frontend owner reconciles UI behavior with the agreed contract. The business analyst keeps requirements and acceptance criteria aligned. Oudai verifies actual API behavior and returns evidence for traceability.

## 5.4 Fact-Finding and Requirements Analysis

### Fact-finding and evidence

| Technique | Material and finding | Evidentiary limit |
|---|---|---|
| Document review | ANN identifies the required analysis sections and techniques. PLAN §§1, 4–8 and 13 establish the problem, constraints, needs and proposed acceptance outcomes. | Course instructions and a team design proposal. |
| Document and repository review | API (draft), frontend code, synthetic fixtures and 13 UX figures establish the demo behavior. BE’s OpenAPI, controllers, DTOs, use cases and migrations describe the initial room-booking implementation. See [feature evidence](feature-coverage.md). | Static inspection and existing UX captures. No server or database execution for this contribution. |
| Preliminary artifact review | PRE includes draft requirements, diagrams, an in-process mock suite and a historical run report. Its examples suggested checks for stale approval, safe denial logging and resource suitability. | Historical mock evidence only. The run used a different commit and was not repeated for this contribution. |
| Stakeholder fieldwork | Interview, survey and observation evidence was unavailable. | No clinical stakeholder sign-off or real-hospital process measurements are claimed. |

The [fishbone](diagrams/01-fishbone.svg) organizes possible causes derived from the design brief. The team should treat the causes as hypotheses during review.

### Requirements review with the team lead

Use this checklist for the review with KROW. The checks and decisions are pending. Record the date, reviewer, decision and affected requirement or criterion in the [decision register](feature-coverage.md#decisions-for-krow) after the review takes place.

- [ ] Confirm which PLAN Must outcomes ship. Identify the release scope for broader resource maintenance, case or booking changes, and readiness.
- [ ] Confirm who can set clinical priority, maintain resources, modify cases and record readiness, and which reads each role can perform.
- [ ] Agree planning windows, resource eligibility, turnover and overlap boundaries, and the precedence between room downtime and existing bookings.
- [ ] Agree the frontend/backend route and error mappings, the behavior for stale approvals, and the audit and outbox requirements.
- [ ] Review the pending acceptance outcomes with Oudai and identify the repository revision and execution evidence needed to sign off each gap.

### Functional requirements

**Must** marks the recommended MVP or a PLAN §13 Must outcome. **Planned** marks a documented target whose release treatment needs confirmation. **Should** marks a lower-priority acceptance or reporting item. Open release decisions appear in [the decision register](feature-coverage.md#decisions-for-krow).

| ID | Requirement | Priority | PLAN basis |
|---|---|---|---|
| FR-01 | Authenticate users and enforce the agreed permissions on the server for protected operations. | Must | §§4, 8, 13 |
| FR-02 | Accept authorized submission of a surgery request with a synthetic code, responsible surgeon, duration, priority and resource requirements. Make the submitted request available for scheduling. | Must | §§4, 6–7, 13 |
| FR-03 | Validate case data against the agreed fields and domain rules, including positive duration and authorized priority. Return actionable field errors and withhold invalid submissions. | Must | §§5–7 |
| FR-04 | Provide room, staff and equipment registry data for authorized viewing and planning. Use current capabilities, qualifications, status and availability in scheduling. | Must | §§4, 6–7 |
| FR-05 | Generate candidate room/time/team/equipment combinations for the planning window using a consistent view of case requirements and planning data. | Must | §§4–6 |
| FR-06 | Exclude candidates that breach any hard constraint and return relevant rejection reasons. Report when no feasible option remains. | Must | §§5–6, 13 |
| FR-07 | Rank feasible options under the agreed scoring policy and explain the reasons and trade-offs. Present them for scheduler selection. | Must | §§5–6, 9, 13 |
| FR-08 | Require explicit scheduler approval of a valid case-linked proposal. Recheck current eligibility, availability and conflicts within the approval transaction. Confirm only a committed assignment. | Must | §§5–8, 13 |
| FR-09 | Make only approved, still-active assignments eligible for publication. Provide the resulting schedule to authorized viewers. | Must | §§4–5, 13 |
| FR-10 | Enforce case and assignment cancellation rules. Release allocations from a validly cancelled booking and preserve the action in history. | Must | §§4, 9, 13 |
| FR-11 | Enforce required room setup and turnover intervals during proposal and approval checks. | Must | §§4–7 |
| FR-12 | Retain attributable audit records covering case creation/submission, proposal, approval, cancellation and modification. Safely record denied approval attempts. | Must | §§4, 8, 13 |
| FR-13 | Commit the booking and its associated outbox event atomically. Preserve pending notification events across retry and avoid duplicate effective delivery. | Must for atomic event write in the selected design; Should for retry acceptance | §§6, 8–9, 13 |
| FR-14 | Provide authorized daily schedule and operational reporting, including utilization and exception summaries within the approved release scope. | Should for extended reporting; FR-09 governs approved schedule visibility | §4, Recommended MVP |
| FR-15 | Maintain room, staff, equipment and valid availability windows under authorized operations, with an explicit policy for overlapping windows. | Planned; registry is MVP | §§4, 7, 11A |
| FR-16 | Support authorized case updates and modification of published assignments under the agreed lifecycle. Recheck the constraints affected by allocation changes and record them. | PLAN §13 Must outcome says “cancel or modify”; confirm the modification release boundary | §§4, 8–9, 13 |
| FR-17 | Record turnover and readiness and release a room only after applicable checks succeed, under agreed permissions and transitions. | Planned; buffer enforcement is covered by FR-11 | §§4, 9, 11A |

### Non-functional requirements

| ID | Quality requirement | Evidence to obtain |
|---|---|---|
| NFR-01 | Enforce least privilege through server-side authorization. | Compare allowed and denied operations to the signed-off role matrix. |
| NFR-02 | Use minimal, synthetic data throughout the demo, including free text and exported evidence. | Review seed data, screenshots, video and logs for real identifiers. |
| NFR-03 | Keep booking state consistent across competing requests and failed writes. | Demonstrate persisted state after overlapping approvals and a failed booking/event write. |
| NFR-04 | Make workflow changes auditable with actor, action, target, time and change summary. | Correlate accepted changes and denied approvals with safe dated records. |
| NFR-05 | Provide readable field, conflict and ranking feedback and allow core operations by keyboard. | Human walkthrough of validation, no-option and stale states after UI integration. |
| NFR-06 | Keep committed notification events recoverable without duplicate effective delivery. | Record persisted pending state and recovery evidence for the Should scenario. |
| NFR-07 | Preserve the documented module boundaries and keep domain rules independent of UI and storage details. | Team lead’s source and architecture review. |
| NFR-08 | Support troubleshooting through meaningful errors, structured logs, correlation IDs and health evidence as planned. | Inspect the deployed behavior and sanitized diagnostic records. |
| NFR-09 | Support repeatable verification with representative synthetic seed data and traceable acceptance criteria. | Record a repeatable clean setup and attach dated evidence to the matrix. |

The sources give no performance or uptime target. The [decision register](feature-coverage.md#decisions-for-krow) records open policies and parameters. The [business rules](business-rules.md) distinguish hard feasibility conditions from soft scoring preferences.
