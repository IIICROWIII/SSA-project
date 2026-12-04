# Analysis figures and workflow reconciliation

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

Export UML with Java, PlantUML and Graphviz (`dot` on PATH), then run the Python 3.10+ source from the repository root. The Python source also adds an explicit white background to the UML SVGs for report import. The delivered UML was rendered with PlantUML 1.2025.4. [PlantUML activity notation](https://plantuml.com/activity-diagram-beta)

```powershell
$plantUmlJar = 'C:\path\to\plantuml.jar'
java -jar $plantUmlJar -charset UTF-8 -failfast2 -tsvg 'docs/analysis/diagrams/*.puml'
python docs/analysis/diagrams/render_analysis.py
```

Use portrait pages for the UML figures and landscape pages for the fishbone and DFDs. For print, the split Level 0 and Level 1 PNGs keep flow labels larger than the overview versions. The separate feasibility and approval PNGs fit on portrait pages. The DFD labels use plain SVG text above the arrows for compatibility with report importers.

## Case creation and submission

UC-01 follows PLAN §6 intake and the draft form: the user submits case details and resource needs, SurgiFlow checks authorization and validates the request, and a valid save returns a synthetic case code and submitted state. Field errors allow correction and another attempt. Permission and save failures return distinct outcomes. The [surgeon user flow](../ux/02-User-flow-Surgeon.png), [intake wireframe](../ux/08-Wireframe-D-New-case.png) and [validation capture](../ux/11-Screenshot-New-case-validation.png) show the matching user journey. “Waiting” is the display label for `SUBMITTED`. The backend UI adapter maps its internal `REQUESTED` status to that label’s `SUBMITTED` value. The UX path continues to cancellation or scheduling; UC-05 and UC-04 cover those business outcomes. Clinical priority authority and lifecycle remain under Q-02 to Q-04.

## Proposal generation and ranking

UC-03 models PLAN §§5–6. An eligible case is evaluated using case requirements, a planning window, resource availability and existing allocations. Hard-rule failures produce reasons. Feasible combinations proceed to ranking and explanation. Zero feasible options are a valid result; identity, case-state and planning-data failures are errors. The [scheduler flow](../ux/01-User-flow-Scheduler.png), [case detail wireframe](../ux/07-Wireframe-C-Case-detail.png) and [proposal capture](../ux/10-Screenshot-Proposals.png) show the front-end interactions. A different planning day, suggested as user-facing recovery in the UX flow, requires an eligible case date or an approved change workflow. The mock uses the case’s preferred date and exposes no edit action. Q-04 to Q-07 cover these assumptions and the final explanation policy.

## Booking approval and confirmation

UC-04 separates selection, authorization, eligibility, current feasibility and commit. A successful confirmation follows the assignment, case change and booking event commit. Draft UX shows a stale warning and offers regeneration, and board visibility follows a successful approval. PLAN allows rejection or recalculation of stale proposals and only permits approved assignments to be published. Q-08 to Q-10 record the response, publication and audit decisions. The [stale capture](../ux/12-Screenshot-Stale-proposal.png) and [board capture](../ux/09-Screenshot-OR-board.png) show the matching visible states.

The [navigation map](../ux/03-Navigation-map.png) represents screen permissions. UC-02 follows the draft data access for the resource registry, which other authenticated screens also call. In the use case diagram, the amber group marks UC-09, UC-10 and UC-11 as pending authorization. Actor links appear only where PLAN or the frontend draft provides an association. The [frontend architecture figure](../ux/04-Frontend-architecture.png) covers the client and the proposed connection to Spring Boot and PostgreSQL. The [login wireframe](../ux/05-Wireframe-A-Login.png), [board wireframe](../ux/06-Wireframe-B-OR-board.png) and [login capture](../ux/13-Screenshot-Login.png) support the actor and view context. The modeled workflows are target behavior. [Contract differences](feature-coverage.md#frontend-and-backend-contract-differences) identify where current server source differs from the UML and UX. See the [outstanding design deliverables](report-checklist.md#outstanding-team-requirements) for §5.7 and §5.8 coordination.

## DFD scope and balance

This logical DFD models intake, cancellation, scheduling, reads, and the resource registration and room-block writes visible in backend source. It includes booking-event recording as target behavior. Case and schedule reads, registry and downtime reads, and audit queries go through 4.0. Registration and room-block writes go through 5.0. The shared D3 store makes those facts available to 3.0 and its children. Level 1 decomposes 3.0 only.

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
