# Decision tables and rule reduction

These limited-entry tables use Y (satisfied), N (failed) and – (the outcome is independent of this condition). The full tables enumerate all 16 logical combinations, including combinations that would never be evaluated after an earlier guard fails. The reduced rules are disjoint, cover the full input space, and retain the same actions. The [report figure](diagrams/09-decision-tables.svg) presents both views.

## Candidate feasibility (UC-03)

Evaluate after an authorized, eligible case has planning data. Evaluate each candidate against:

- **Room** — room active and has all required capabilities (BR-04, HC-01).
- **Staff** — required staff eligible and available under the agreed rules (BR-05, HC-02).
- **Equipment** — suitable required equipment available (BR-06, HC-03).
- **Intervals** — no overlap and applicable buffers and planning/availability limits satisfied (BR-07, BR-08, HC-04, HC-05, HC-06).

**Rank** passes the candidate to feasible-only scoring (BR-09). **Exclude and explain** removes it from ranking and derives relevant reasons from the failed checks. A dash affects the decision to exclude, while reason derivation still uses the observed failures. The agreed API reason granularity determines how reasons are grouped for the user. If every candidate is excluded, return an empty proposal list and constraint reasons (AC-15).

### Full candidate rules

| Rule | Room | Staff | Equipment | Intervals | Action |
|---|---|---|---|---|---|
| C01 | N | N | N | N | Exclude and explain |
| C02 | N | N | N | Y | Exclude and explain |
| C03 | N | N | Y | N | Exclude and explain |
| C04 | N | N | Y | Y | Exclude and explain |
| C05 | N | Y | N | N | Exclude and explain |
| C06 | N | Y | N | Y | Exclude and explain |
| C07 | N | Y | Y | N | Exclude and explain |
| C08 | N | Y | Y | Y | Exclude and explain |
| C09 | Y | N | N | N | Exclude and explain |
| C10 | Y | N | N | Y | Exclude and explain |
| C11 | Y | N | Y | N | Exclude and explain |
| C12 | Y | N | Y | Y | Exclude and explain |
| C13 | Y | Y | N | N | Exclude and explain |
| C14 | Y | Y | N | Y | Exclude and explain |
| C15 | Y | Y | Y | N | Exclude and explain |
| C16 | Y | Y | Y | Y | Rank |

### Reduced candidate rules

| Rule | Room | Staff | Equipment | Intervals | Action | Full rules covered |
|---|---|---|---|---|---|---|
| C-R1 | N | – | – | – | Exclude and explain | C01–C08 |
| C-R2 | Y | N | – | – | Exclude and explain | C09–C12 |
| C-R3 | Y | Y | N | – | Exclude and explain | C13–C14 |
| C-R4 | Y | Y | Y | N | Exclude and explain | C15 |
| C-R5 | Y | Y | Y | Y | Rank | C16 |

Groups of 8, 4, 2, 1 and 1 map the 16 full rules to five. Each exclusion group matches the first failed condition in the table order, with the same exclusion action and the same rule for deriving explanations. Relevant checks are AC-02, AC-04, AC-09, AC-10, AC-11 and AC-15.

## Booking approval (UC-04)

Evaluate after receiving a processable approval request. Malformed requests and failures to load or commit authoritative data are handled as errors in the workflow. This table separates eligibility from a successful write.

- **Auth** — current session and scheduler approval permission (BR-01). Denial distinguishes missing session from an unauthorized role under the draft. Handle safe denial recording under BR-14.
- **Case** — requested case exists. Cases are looked up after authorization.
- **State** — case is still eligible (BR-10).
- **Current** — selected option is valid for that case and still feasible under current facts and applicable hard rules, in the approval transaction (BR-11).

Record a conflict/invalid selection without changing the booking. A stale overlap maps to the draft’s stale rejection and regeneration path. Confirm approval error precedence and exact outcomes at Q-08. **Attempt commit** permits the atomic write (BR-11, BR-15). Return confirmation only if the transaction succeeds (AC-16, AC-17).

### Full approval rules

| Rule | Auth | Case | State | Current | Action |
|---|---|---|---|---|---|
| A01 | N | N | N | N | Deny |
| A02 | N | N | N | Y | Deny |
| A03 | N | N | Y | N | Deny |
| A04 | N | N | Y | Y | Deny |
| A05 | N | Y | N | N | Deny |
| A06 | N | Y | N | Y | Deny |
| A07 | N | Y | Y | N | Deny |
| A08 | N | Y | Y | Y | Deny |
| A09 | Y | N | N | N | Case missing |
| A10 | Y | N | N | Y | Case missing |
| A11 | Y | N | Y | N | Case missing |
| A12 | Y | N | Y | Y | Case missing |
| A13 | Y | Y | N | N | Invalid state |
| A14 | Y | Y | N | Y | Invalid state |
| A15 | Y | Y | Y | N | Stale or infeasible |
| A16 | Y | Y | Y | Y | Attempt commit |

### Reduced approval rules

| Rule | Auth | Case | State | Current | Action | Full rules covered |
|---|---|---|---|---|---|---|
| A-R1 | N | – | – | – | Deny | A01–A08 |
| A-R2 | Y | N | – | – | Case missing | A09–A12 |
| A-R3 | Y | Y | N | – | Invalid state | A13–A14 |
| A-R4 | Y | Y | Y | N | Stale or infeasible | A15 |
| A-R5 | Y | Y | Y | Y | Attempt commit | A16 |

Groups of 8, 4, 2, 1 and 1 map the 16 full rules to five. If authorization fails, every combination has the same denial, even when the case is missing or the slot conflicts. The next three outcomes depend on the first failed guard after authorization. Only A-R5 can lead to a booking. Relevant checks are AC-05, AC-08, AC-12, AC-16, AC-17, AC-29 and AC-30.
