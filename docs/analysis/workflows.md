# Analysis workflows and diagrams

The UML activities and logical data flows model target behavior. The [feature coverage matrix](feature-coverage.md) identifies the subset supported by the current room-only backend.

## Report figures

| Figure | SWE307 use | Editable source |
|---|---|---|
| [01 Fishbone](diagrams/01-fishbone.svg) | §5.4 · possible causes of conflicting or unsuitable OR assignments | [Python source](diagrams/render_analysis.py) |
| [02 UML use case](diagrams/02-use-cases.svg) | §5.6 · UC-01 through UC-11 and their authorization status | [PlantUML source](diagrams/02-use-cases.puml) |
| [03 UML activity · case submission](diagrams/03-case-submission.svg) | §5.6 · UC-01 | [PlantUML source](diagrams/03-case-submission.puml) |
| [04 UML activity · proposals](diagrams/04-proposal-generation.svg) | §5.6 · UC-03 | [PlantUML source](diagrams/04-proposal-generation.puml) |
| [05 UML activity · approval](diagrams/05-booking-approval.svg) | §5.6 · UC-04 | [PlantUML source](diagrams/05-booking-approval.puml) |
| [06 DFD context](diagrams/06-dfd-context.svg) | §5.6 · external flows and system boundary | [Python source](diagrams/render_analysis.py) |
| [07 DFD Level 0](diagrams/07-dfd-level-0.svg) | §5.6 · five logical processes and stores, including registry registration and room blocks | [Python source](diagrams/render_analysis.py) |
| [08 DFD Level 1](diagrams/08-dfd-level-1.svg) | §5.6 · process 3.0 decomposed into candidate filtering, ranking and approval | [Python source](diagrams/render_analysis.py) |
| [09 Decision tables](diagrams/09-decision-tables.svg) | §5.6 · original and reduced rules for feasibility and approval | [Markdown tables](decision-tables.md), [Python source](diagrams/render_analysis.py) |

Regenerate the figures with Java, PlantUML 1.2025.4, Graphviz (`dot` on PATH) and Python 3.10+. The Python generator also applies a white background to the UML SVGs for document import. [PlantUML activity notation](https://plantuml.com/activity-diagram-beta)

```powershell
$plantUmlJar = 'C:\path\to\plantuml.jar'
java -jar $plantUmlJar -charset UTF-8 -failfast2 -tsvg 'docs/analysis/diagrams/*.puml'
python docs/analysis/diagrams/render_analysis.py
```

The DFD labels use plain SVG text above the arrows for compatibility with document importers.

## Case creation and submission

UC-01 covers case entry, authorization, validation and confirmation under PLAN §6. Invalid fields can be corrected and resubmitted. The current UI case adapter maps `REQUESTED` to `SUBMITTED`, shown as “Waiting”. Clinical priority authority and lifecycle remain open under Q-02 to Q-04. The prototype shows the entry and validation states. [Surgeon flow](../ux/02-User-flow-Surgeon.png), [intake wireframe](../ux/08-Wireframe-D-New-case.png), [validation capture](../ux/11-Screenshot-New-case-validation.png)

## Proposal generation and ranking

UC-03 evaluates a case against the planning window, resource availability and existing allocations before ranking feasible options. An empty feasible set returns reasons. Identity, case-state and planning-data failures return errors. The prototype includes ranking and score explanations. The current HTTP adapter displays room-only feasibility results. Q-04 to Q-07 cover lifecycle, planning inputs and ranking policy. [Scheduler flow](../ux/01-User-flow-Scheduler.png), [case detail wireframe](../ux/07-Wireframe-C-Case-detail.png), [prototype proposal capture](../ux/10-Screenshot-Proposals.png)

## Booking approval and confirmation

UC-04 separates selection, authorization, current feasibility and commit. Confirmation follows the atomic assignment, case change and booking event write in the target design. PLAN permits rejection or recalculation of stale proposals. Q-08 to Q-10 cover conflict recovery, publication and audit. The captures illustrate prototype behavior. [Stale proposal](../ux/12-Screenshot-Stale-proposal.png), [OR board](../ux/09-Screenshot-OR-board.png)

The UML actor links reflect PLAN and the frontend target contract. The amber group marks authorization as pending for UC-09 to UC-11. Screen permissions in the UX navigation map describe the client. The backend verification state is recorded in the contract comparison. [Navigation map](../ux/03-Navigation-map.png), [contract differences](feature-coverage.md#frontend-and-backend-contract-differences)

## DFD scope and balance

The logical DFD models intake, cancellation, scheduling, reads, resource registration and room blocks. It includes target booking-event recording. Process 4.0 handles case, schedule, resource, downtime and audit queries. Process 5.0 writes registration and room blocks to D3, which supplies planning data to 3.0. Level 1 decomposes 3.0 only.

| Planned scope kept outside this DFD slice | Where to review |
|---|---|
| Broader registry editing and staff/equipment availability maintenance | UC-09, FR-15, Q-01, Q-05 |
| Case or published assignment modification | UC-10, FR-16, Q-04 |
| Explicit turnover/readiness records and room release | UC-11, FR-17, Q-11 |
| Separate publication, extended reporting and notification delivery | FR-09, FR-14, FR-13; Q-09, Q-10, Q-11 |

E1 is the single external entity **OR system users**, grouping the five PLAN actor roles. F11 and F12 show registry data crossing that boundary. The permitted roles for those writes remain open under Q-01. Protected requests carry session context in the target design. D1–D5 are logical stores, and repeated symbols with identical IDs refer to the same entity or store. D3 includes registry and availability data. D5 groups audit records and pending events. The activity figures show execution order.

### Context to Level 0 boundary

| Flow | Direction | Payload meaning | Level 0 process |
|---|---|---|---|
| F01 | E1 → 0 | Sign-in or demo account-list request | 1.0 |
| F02 | 0 → E1 | Session, demo accounts or sign-in error | 1.0 |
| F03 | E1 → 0 | Case submission fields or cancellation request and reason | 2.0 |
| F04 | 0 → E1 | Case status/result, validation or denial/error | 2.0 |
| F05 | E1 → 0 | Request for proposals for a case | 3.0 |
| F06 | 0 → E1 | Ranked options with reasons, empty result with reasons or request error | 3.0 |
| F07 | E1 → 0 | Approval request with selected proposal | 3.0 |
| F08 | 0 → E1 | Booking confirmation or denial, stale, lifecycle or other approval error | 3.0 |
| F09 | E1 → 0 | Case, schedule, resource registry, room downtime or audit query | 4.0 |
| F10 | 0 → E1 | Authorized view result or read error | 4.0 |
| F11 | E1 → 0 | Room, staff or equipment registration data, or a room downtime request | 5.0 |
| F12 | 0 → E1 | Stored registry or room-block record, or a validation/conflict error | 5.0 |

All 12 external flows appear once at both levels with the same direction and payload. Level 0 adds internal reads and writes through processes.

### Level 0 process 3.0 to Level 1 boundary

| Flow | Process 3.0 direction | Level 1 counterpart |
|---|---|---|
| F05 | E1 → 3.0 | E1 → 3.1 (proposal request) |
| F06 | 3.0 → E1 | 3.2 → E1 (proposals, reasons or error) |
| F07 | E1 → 3.0 | E1 → 3.3 (approval selection) |
| F08 | 3.0 → E1 | 3.3 → E1 (booking outcome or error) |
| S01 | D2 → 3.0 | D2 → 3.1 and 3.3 (case requirements and state) |
| S02 | D3 → 3.0 | D3 → 3.1 and 3.3 (resource and availability facts) |
| S03 | D4 → 3.0 | D4 → 3.1 and 3.3 (existing allocations) |
| S04 | 3.0 → D2 | 3.3 → D2 (updated case status on commit) |
| S05 | 3.0 → D4 | 3.3 → D4 (approved assignment on commit) |
| S06 | 3.0 → D5 | S06a from 3.2 (proposal audit); S06b from 3.3 (approval or denial audit, plus a booking event on success) |

3.1 passes feasible candidates, rejection reasons or a request error to 3.2 as internal flow T01. The selection returns through E1 in F07. 3.3 rereads the current stores because the original planning snapshot may be stale. S06a and S06b together carry the parent’s S06 payload. The [decision tables](decision-tables.md) specify which business outcomes follow failed feasibility and approval checks.
