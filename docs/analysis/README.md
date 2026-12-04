# SurgiFlow analysis

SurgiFlow coordinates operating-room case requests, resources and scheduling. The requirements and models describe the target system. The verification documents compare that target with source at `761d1899a22de4a9927ae70e5db8b3c1882943b6` on `origin/main` and identify where runtime evidence is still pending.

| Topic | Documents |
|---|---|
| §5.2 Problem, scope and stakeholders | [Problem and scope](requirements.md#52-problem-definition-scope-and-stakeholders) |
| §5.4 Fact-finding and requirements | [Evidence, functional and quality requirements](requirements.md#54-fact-finding-and-requirements-analysis), [business rules and constraints](business-rules.md), [fishbone](diagrams/01-fishbone.svg) |
| §5.6 Analysis models | [Use cases](use-cases.md), [user stories](user-stories.md), [UML and data flows](workflows.md), [decision tables](decision-tables.md) |
| Verification | [Feature coverage and technical decisions](feature-coverage.md), [acceptance traceability](traceability-matrix.md), [API verification handoff](oudai-handoff.md) |

## Technical sources

| Source | Purpose |
|---|---|
| *SurgiFlow Architecture and Team Work Plan* (PLAN), §§1, 4–8, 13 and Recommended MVP Boundary | Target scope, module boundaries, scheduling rules and acceptance criteria. |
| [Frontend target contract](../../frontend/API_CONTRACT.md), [HTTP adapter](../../frontend/src/api/httpApi.ts), [mock scheduler](../../frontend/src/scheduling/mockScheduler.ts) and [UX models](../ux) | Target interface, current client mappings and prototype behavior. |
| [Backend OpenAPI](../api-contract.yaml) and [backend source](../../backend/src/main) | API definitions, controllers, domain logic and migrations. |
| [G2 integration decisions](../G2-Integration-Decisions.md), [integration matrix](../Frontend_Backend_Integration_Matrix.md), [verification summary](../Verification_Summary.md#source-level-readiness) | Source alignment, implementation gaps and execution status. |
