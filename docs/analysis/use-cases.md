# Detailed use cases

The [UML use case diagram](diagrams/02-use-cases.svg) includes UC-01 through UC-11. UC-09 through UC-11 appear in the authorization-pending group. The backend has partial support for UC-09 through registration and room downtime. Outcome codes below are from the frontend draft. The [traceability matrix](traceability-matrix.md) defines each cited acceptance criterion, and [feature coverage](feature-coverage.md) records current backend differences.

## UC-01 Submit a surgery case

**Actor and entry.** An authenticated surgeon or scheduler submits a request under the draft role policy. Authority to set or relay clinical priority requires confirmation.

**Main flow.** (1) The requester enters procedure, responsible surgeon, duration, recorded priority, room capability and equipment requirements, and planning date/time preference. Optional notes use synthetic information. (2) The requester submits. (3) SurgiFlow checks permissions, priority authority and case fields. (4) SurgiFlow saves the request with a synthetic code and records submission. (5) It returns the submitted case for scheduling.

**Alternatives and exit.** Missing or invalid fields return field feedback and allow correction. A missing session or insufficient permission returns a denial. If saving fails, the system returns an error and does not report submission success. The draft saves directly as `SUBMITTED` (“Waiting” in the UI).

**Trace.** FR-01, FR-02, FR-03, FR-12 · BR-01, BR-02, BR-03, BR-14, BR-18 · AC-01, AC-13, AC-14, AC-18, AC-27, AC-28.

## UC-02 View the resource registry

**Actor and entry.** An authorized reader needs resource information. The draft endpoint supports authenticated reads; the Resources screen is limited to the scheduler and department administrator.

**Main flow.** (1) Request resource data. (2) SurgiFlow checks read access. (3) It returns permitted room capabilities/status, staff roles and qualifications, and equipment types/status. This information supports case intake and scheduling.

**Alternatives and exit.** A denied request returns no protected data. Unavailable data produces a read error. Reading leaves registry records unchanged. Maintenance is covered by UC-09.

**Trace.** FR-01, FR-04 · BR-01, BR-04, BR-05, BR-06, BR-16 · AC-18, AC-20.

## UC-03 Generate and compare proposals

**Actor and entry.** An authenticated scheduler requests proposals for an eligible case. The draft uses the submitted case’s planning date.

**Main flow.** (1) SurgiFlow verifies permission and case eligibility. (2) It reads the case, planning window, resources, availability and approved allocations consistently. (3) It generates combinations and excludes those that fail applicable hard checks. (4) It ranks the feasible set by the agreed policy and returns options, score reasons and relevant rejection information. (5) The scheduler reviews the result and may select an option for UC-04 or leave the case waiting. The proposal action is auditable under PLAN §8.

**Alternatives and exit.** A missing case or invalid state returns a distinct error. A planning-data or processing failure returns an error. Successful evaluation with zero feasible slots returns readable constraint reasons. No outcome in UC-03 creates a booking.

**Trace.** FR-04, FR-05, FR-06, FR-07, FR-11, FR-12 · BR-04, BR-05, BR-06, BR-07, BR-08, BR-09, BR-10, BR-14 · AC-02, AC-03, AC-04, AC-09, AC-10, AC-11, AC-15, AC-24, AC-28, AC-29.

## UC-04 Approve a proposal

**Actor and entry.** The scheduler has an option returned for the case and chooses it explicitly.

**Main flow.** (1) The scheduler requests approval. (2) SurgiFlow checks permission and case eligibility. (3) In the approval transaction it confirms that the choice is valid for that case, reads current planning facts, and rechecks hard constraints. (4) It commits the approved assignment, case status update and event atomically. (5) It records the change in audit history and confirms the committed assignment. The draft shows an `APPROVED` assignment and `SCHEDULED` case on the board; the publication policy remains open.

**Alternatives and exit.** Deny unauthenticated or unauthorized requests and apply safe recording to unauthorized approval as agreed. Return a missing-case or lifecycle error when applicable. Return a stale/infeasible outcome if availability changed or constraints no longer hold. The draft asks the scheduler to regenerate. On commit failure, report an error and leave no partial booking. In a race for the same resource, at most one conflicting approval can succeed. After successful commit, the planned notification process may retry a delivery without changing the booking or repeating the effective notification.

**Trace.** FR-01, FR-06, FR-08, FR-09, FR-11, FR-12, FR-13 · BR-01, BR-07, BR-08, BR-10, BR-11, BR-12, BR-14, BR-15 · AC-03, AC-05, AC-07, AC-08, AC-11, AC-12, AC-16, AC-17, AC-25, AC-28, AC-29, AC-30.

## UC-05 Cancel a case and release its allocation

**Actor and entry.** Under the draft, an authenticated scheduler or the responsible surgeon requests cancellation of an existing case and provides a reason.

**Main flow.** (1) SurgiFlow checks role, ownership where applicable, case state and reason. (2) It changes the case to `CANCELLED`, cancels any approved allocation, and records the actor and reason. (3) It returns the resulting status and reflects released capacity in the schedule.

**Alternatives and exit.** A missing case, denied permission, blank reason or invalid state returns the corresponding failure. A rejected request leaves case and allocation unchanged. The draft accepts submitted and scheduled cases and rejects completed or already cancelled cases.

**Trace.** FR-01, FR-09, FR-10, FR-12 · BR-01, BR-12, BR-13, BR-14 · AC-06, AC-19, AC-24.

## UC-06 View the approved schedule and operational summaries

**Actor and entry.** An authenticated reader with the applicable permission selects a date or report.

**Main flow.** (1) SurgiFlow checks access. (2) It reads the applicable cases, resources and assignments. (3) It shows approved assignments and room buffers. The current board also shows waiting cases separately and calculates overall utilization. Approved release scope determines which additional utilization and exception summaries are available.

**Alternatives and exit.** A day without bookings shows an empty schedule. Failure to load data returns an error. A denied request returns no protected data.

**Trace.** FR-01, FR-09, FR-11, FR-14 · BR-01, BR-08, BR-12 · AC-25, AC-26, AC-28.

## UC-07 Start a session

**Actor and entry.** A SurgiFlow user presents the sign-in information required by the agreed mechanism. The draft uses synthetic demo accounts and a bearer token.

**Main flow.** (1) SurgiFlow validates the supplied identity. (2) It establishes the authenticated identity and associated role. (3) Subsequent protected requests use that context.

**Alternatives and exit.** Invalid sign-in does not establish a session. A missing or invalid session attempting a protected operation is denied. Demo account listing and sign-in handling follow the draft contract pending agreement.

**Trace.** FR-01 · BR-01, BR-18 · AC-18, AC-27.

## UC-08 Review audit history

**Actor and entry.** A user with audit-read access requests a full or case-specific history. Draft API applies general authenticated read access.

**Main flow.** (1) SurgiFlow checks access and selects the requested records. (2) It shows attributable event summaries with identity, action, target and time. (3) The reviewer can relate a record to the relevant business operation.

**Alternatives and exit.** An empty history returns no events. Unauthorized reads disclose no protected data. Safe records for denied approval depend on the agreed policy.

**Trace.** FR-01, FR-12 · BR-01, BR-14 · AC-08, AC-24.

## UC-09 Maintain registry information and availability

**Actor and entry.** The operation requires an authorized actor in the target design. The backend foundation has registration and room-block writes. The authorized roles and broader update operations remain open under Q-01 and Q-05.

**Main flow.** (1) The actor submits a room, staff, equipment or availability change. (2) SurgiFlow validates permission, data and time ranges. (3) It applies the agreed overlap policy and saves valid changes for use by later scheduling checks.

**Alternatives and exit.** Refuse unauthorized changes and invalid intervals. Resolve or reject overlapping windows according to the agreed policy. Availability changes can make an outstanding proposal stale under UC-04.

**Trace.** FR-01, FR-04, FR-15 · BR-01, BR-04, BR-05, BR-06, BR-16 · AC-20, AC-21.

## UC-10 Modify a case or published assignment

**Actor and entry.** An authenticated actor with the relevant change permission requests a modification. Actor, lifecycle and release boundary are pending Q-01 and Q-04.

**Main flow.** (1) SurgiFlow checks the current state, permission and requested change. (2) It validates updated details and rechecks any affected allocation constraints. (3) It saves the permitted change and audit record. The schedule reflects the valid result where applicable.

**Alternatives and exit.** An unauthorized, invalid or conflicting change leaves the existing case or booking intact. The resulting states and need for reapproval follow the agreed policy.

**Trace.** FR-01, FR-03, FR-06, FR-09, FR-12, FR-16 · BR-01, BR-11, BR-14, BR-19 · AC-22, AC-24.

## UC-11 Record turnover and readiness

**Actor and entry.** The operation requires an authorized actor and a room or assignment. Role and readiness states are pending Q-11.

**Main flow.** (1) The actor records the applicable turnover or readiness facts. (2) SurgiFlow checks permission, validity and room release conditions. (3) It uses accepted readiness information when determining room availability.

**Alternatives and exit.** A failed check or required buffer blocks release. A rejected entry cannot make a room available prematurely.

**Trace.** FR-01, FR-11, FR-17 · BR-01, BR-08, BR-17 · AC-11, AC-23.
