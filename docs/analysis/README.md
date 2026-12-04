# SurgiFlow business analysis

SWE307 Software Systems Analysis and Design · Ouroboros, Group 22 · Abdülaziz Aslan, Business Analyst and QA / Test Engineer

This is the analysis baseline for team review. The repository evidence was checked on 4 December 2026 at `90ce27a382ce1175cc57fca5aa17ede642e161bd` on `origin/main`. It contains Abed Alazez Al Mohamad’s frontend and UX materials and KROW’s Spring Boot backend foundation, six Flyway migrations, a PostgreSQL Compose file and an initial OpenAPI contract. The backend now has case intake, resource registration and reads, room downtime, room/time proposals and a transactional room booking path. The client still defaults to browser mocks. The [contract comparison](feature-coverage.md#frontend-and-backend-contract-differences) and [matrix](traceability-matrix.md) identify scope and integration gaps. API execution results and human acceptance are pending. No Oudai-owned Postman or verification artifacts appeared in this revision.

## Report sections

| Report section | Contribution |
|---|---|
| 5.2 Problem Definition, Scope and Stakeholders | [Problem, objectives, scope and stakeholder analysis](requirements.md#52-problem-definition-scope-and-stakeholders) |
| 5.4 Fact-Finding and Requirements Analysis | [Fact-finding, functional and non-functional requirements](requirements.md#54-fact-finding-and-requirements-analysis), [constraint and business rules](business-rules.md), [fishbone and source](workflows.md#report-figures) |
| 5.6 Analysis Models | [Detailed use cases](use-cases.md), [user stories](user-stories.md), [UML and DFD figures with balancing ledger](workflows.md), [decision tables and rule reduction](decision-tables.md) |
| 5.12 Implementation and Testing | [Feature coverage](feature-coverage.md), [traceability and acceptance criteria](traceability-matrix.md), [verification handoff for Oudai](oudai-handoff.md). These supply expected behavior and observed source evidence for the final test section. |
| 5.13 and 5.14 | [Contribution and AI disclosures; outstanding academic work](report-checklist.md) |

## Evidence register

| Key | Evidence reviewed | Use |
|---|---|---|
| ANN | *SWE307 Term Project Announcement*, Fall 2026, §§2, 4–10 and the Section 5 headings | Mandatory course scope, figures, submissions and disclosures. The instructor’s original remains outside Git. |
| PLAN | *SurgiFlow Architecture and Team Work Plan*, §§1–15, including §11A and Recommended MVP Boundary | Intended scope, modules, rules, release gates and acceptance. The original remains outside Git. |
| OWN | Updated ownership supplied for this contribution | Abdülaziz owns business analysis and traceability. Oudai owns API verification, Postman and API test execution. Abed owns UX and frontend. KROW (Mohannad) owns backend, architecture and integration decisions. |
| API | [Frontend API contract](../../frontend/API_CONTRACT.md), [DTOs](../../frontend/src/types.ts), [API interface](../../frontend/src/api/types.ts), [HTTP adapter](../../frontend/src/api/httpApi.ts) | Draft G2 interface and frontend expectations. |
| BE | [Backend guide](../../backend/README.md), [initial OpenAPI](../api-contract.yaml), [backend decisions](../backend-decisions.md), [controllers and use cases](../../backend/src/main/java/edu/istinye/surgiflow), [migrations](../../backend/src/main/resources/db/migration) | Source-level foundation. Controller and use-case behavior take precedence for implementation observations when server docs differ. G2 sign-off and live results remain open. |
| MOCK | [Mock API](../../frontend/src/api/mockApi.ts), [mock scheduler](../../frontend/src/scheduling/mockScheduler.ts), [synthetic fixtures](../../frontend/src/mocks/fixtures.ts), [time helpers](../../frontend/src/utils/time.ts) | Static evidence of demo behavior and limits. |
| UX | [Frontend guide](../../frontend/README.md), [UI routes](../../frontend/src/App.tsx), [UX folder](../ux) | Role navigation, user flows, wireframes, architecture sketch and screenshots. |
| PRE | Local preliminary analysis package, mock source, run output and report | Historical in-process mock observations. Proposal integrity, denial audit and transaction gaps were rechecked in current source. The package stays outside Git. |

Use ANN for report obligations, PLAN for intended behavior, BE/API/MOCK/UX for the checked revision, and OWN for current work allocation. The backend decisions file proposes a database and environment role for a fourth teammate. The supplied ownership assigns Oudai API verification. Confirm any additional database/environment duty with KROW before attributing it. Record team decisions at [the appropriate integration gate](feature-coverage.md#decisions-for-krow) before changing a requirement or the interpretation of an acceptance result.
