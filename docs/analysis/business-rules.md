# Business rules and scheduling constraints

The rules describe the intended system. References to the draft API and demo settings are subject to G2/G3 decisions. See [feature coverage](feature-coverage.md) for the evidence status.

| ID | Business rule | Source or decision |
|---|---|---|
| BR-01 | Protected actions require a current session and the applicable server-side permission. The scheduler is the approval authority. Denial cannot create or change a booking. | PLAN §§5, 8, 13; Q-01 |
| BR-02 | A submitted case must meet the agreed field and resource requirements and have a positive duration. The API draft creates and submits in one operation and returns `SUBMITTED`. | PLAN §§6–7; API; Q-03, Q-04 |
| BR-03 | An authorized clinical user supplies case priority. The scheduler uses the recorded priority as permitted by policy. Scoring uses recorded priority and leaves clinical urgency to the clinician. | PLAN §§5, 7; Q-02 |
| BR-04 | A candidate room must be active and have every required capability. | PLAN §§5, 7; HC-01 |
| BR-05 | Required staff must meet the agreed qualifications, active status and availability for their assignment. | PLAN §§5, 7; HC-02; Q-05 |
| BR-06 | Required equipment must match the case’s needs and be available for the interval. An unavailable item cannot satisfy a requirement. | PLAN §§5, 7; HC-03 |
| BR-07 | A room, staff member or equipment item cannot be allocated to conflicting assignments. Room occupancy includes required buffers. | PLAN §§5, 7–8; HC-04 |
| BR-08 | Enforce required setup, turnover and planning-window limits. Apply the agreed interval rules to room availability. | PLAN §§5–7; HC-05, HC-06; Q-06 |
| BR-09 | Rank only feasible alternatives. Show how the agreed soft preferences and recorded priority affected the ranking. Leave selection to the scheduler. | PLAN §§5–6, 9; SC-01, SC-02, SC-03, SC-04; Q-07 |
| BR-10 | Generate and approve proposals only for eligible cases. The draft supports these actions for cases in `SUBMITTED` state only. | PLAN §§4, 9; API/MOCK; Q-04 |
| BR-11 | At approval, verify that the selection belongs to the current case and recheck current facts within the same transaction as the write. If the selection has become infeasible, return a safe rejection or fresh alternatives under the agreed policy. Confirm only after commit. | PLAN §§6–8, 13; Q-08 |
| BR-12 | Only approved assignments are eligible for publication. The draft shows them on the board after approval, with room occupancy and buffer. | PLAN §§4–5; API/UX; Q-09 |
| BR-13 | Cancellation must satisfy permissions and lifecycle. The draft requires a reason, allows the scheduler and the responsible surgeon, and rejects cancellation of `CANCELLED` or `COMPLETED` cases. A successful cancellation releases approved allocations and creates history. | PLAN §§4, 9, 13; API/MOCK; Q-01, Q-04 |
| BR-14 | Record relevant events with actor, action, target, time and summary. Capture denied approval safely under the agreed policy. | PLAN §§8, 13; Q-10 |
| BR-15 | Persist the booking and its outbox event atomically. Delivery may be retried without creating a duplicate effect. | PLAN §§6–9, 13; Q-10 |
| BR-16 | An availability window must have a valid time range. Overlaps are resolved under an explicit policy before planning uses the resulting availability. | PLAN §§4, 7; Q-05 |
| BR-17 | Room release in the planned readiness workflow requires applicable checks to pass. A readiness entry cannot bypass a hard buffer. | PLAN §§4–5; Q-06, Q-11 |
| BR-18 | Use only fictional case identifiers and demo data. Keep patient-identifying details out of notes and evidence. | PLAN §§1, 8 |
| BR-19 | A permitted change that affects published allocations must satisfy lifecycle and the applicable hard checks and leave an audit record. | PLAN §§5, 8–9, 13; Q-04 |

## Hard constraints

Failure of any applicable hard rule makes an option infeasible. The explanation must identify the relevant incompatibility or constraint family.

| ID | Check | Example of rejection | Governing rule |
|---|---|---|---|
| HC-01 | Active room with all required capabilities | Inactive room or missing required capability | BR-04 |
| HC-02 | Required team members qualified, active and available | No eligible staff member available for a required role | BR-05 |
| HC-03 | Required equipment suitable and available | Item is under maintenance or suitable inventory is unavailable | BR-06 |
| HC-04 | No overlapping allocation for the same room, staff or equipment | Another approved case occupies the same resource | BR-07 |
| HC-05 | Required setup and turnover are respected | Candidate’s room occupancy intersects a required buffer | BR-08 |
| HC-06 | Case fits the agreed planning window and applicable resource availability windows | Procedure would extend beyond the applicable planning window | BR-08, BR-16 |

## Soft constraints

| ID | Preference in PLAN §5 | Current demo evidence |
|---|---|---|
| SC-01 | Prefer the surgeon’s requested time. | Mock scores the preferred time of day. |
| SC-02 | Reduce idle gaps. | Mock rewards zero or short preceding room gaps. |
| SC-03 | Balance room load. | Mock rewards lower booked room minutes. |
| SC-04 | Minimize schedule changes. | No equivalent scoring factor found. Mock instead also rewards earlier starts for recorded urgent/emergency priority. |

The mock uses one planning date, an 08:00–18:00 procedure window, 30-minute candidate steps, a 30-minute post-case room buffer, half-open intervals and up to three proposals. It allows a procedure to end at 18:00 while its turnover extends past 18:00. It models no independent setup interval or availability windows, checks room buffers on both adjacent assignments, and uses procedure time for staff/equipment overlap. The backend foundation instead uses explicit case window instants and room downtime, and the UI case adapter converts morning/afternoon preferences to strict windows in Europe/Istanbul. Candidate ordering is chronological, with 30-minute steps and up to 20 candidates by default. These parameters require reconciliation before release. See Q-05 to Q-07 in [decisions for KROW](feature-coverage.md#decisions-for-krow).
