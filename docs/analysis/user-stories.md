# User stories

These stories describe target capabilities. Role boundaries follow PLAN and the frontend target contract. See [open technical decisions](feature-coverage.md#open-technical-decisions) for unresolved permissions and the [traceability matrix](traceability-matrix.md) for acceptance criteria.

| ID | Story | Use case | Acceptance |
|---|---|---|---|
| US-01 | As a surgeon submitting a case, I want to specify duration and requirements and see which entries need correction so that the scheduler has a usable request. | UC-01 | AC-01, AC-13, AC-14 |
| US-02 | As a scheduler, I want to see room capabilities, staff qualifications and equipment status so that I can understand which resources can support a request. | UC-02 | AC-20 |
| US-03 | As a scheduler, I want ranked feasible options and clear reasons for exclusions so that I can compare choices or understand why nothing fits. | UC-03 | AC-02, AC-03, AC-04, AC-09, AC-10, AC-11, AC-15, AC-29 |
| US-04 | As a scheduler, I want approval to recheck current availability so that I do not confirm a slot that someone else has already taken. | UC-04 | AC-05, AC-12, AC-16, AC-17, AC-30 |
| US-05 | As a surgeon responsible for a case, I want to cancel it with a reason when plans change so that released capacity can be scheduled again. | UC-05 | AC-06, AC-19 |
| US-06 | As a member of the anesthesia or nursing team with schedule access, I want to see approved assignments and room turnover time so that I can coordinate my work. | UC-06 | AC-25, AC-28 |
| US-07 | As a department administrator with reporting access, I want operational summaries so that I can see how rooms are used and where exceptions arise. | UC-06 | AC-26 |
| US-08 | As a SurgiFlow user, I want protected operations to respect my role so that case and scheduling changes remain under the proper authority. | UC-07, UC-04 | AC-08, AC-18 |
| US-09 | As an authorized audit reader, I want to find who changed a case or booking and when so that I can follow its history. | UC-08 | AC-08, AC-24 |
| US-10 | As an authorized registry maintainer, I want to update resource availability so that new proposals use current information. | UC-09 | AC-21 |
| US-11 | As an authorized case or schedule editor, I want valid changes to retain history and respect resource constraints so that published bookings stay consistent. | UC-10 | AC-22 |
| US-12 | As a user authorized to record room readiness, I want release checks enforced so that a room is not allocated before it is available. | UC-11 | AC-11, AC-23 |
| US-13 | As a scheduler, I want event delivery to recover after an interruption so that a confirmed schedule change can be communicated once. | UC-04 | AC-07, AC-17 |
