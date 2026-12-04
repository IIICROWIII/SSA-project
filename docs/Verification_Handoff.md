# Verification Handoff

1. Start PostgreSQL and the backend from `SurgiFlow/backend` using the documented local settings.
2. Confirm `GET http://localhost:8080/actuator/health` returns `UP`.
3. Import `postman/SurgiFlow_API_Verification.postman_collection.json` into Postman and run in folder order.
4. The early folders exercise source-backed backend flows. The final folder checks the updated `/ui/cases`, schedule-candidate, and assignment-list adapter routes, then probes known missing auth/audit routes.
5. Export the collection run results and update the matrix and summary with actual status codes and response evidence.

The collection uses synthetic records only and does not reset or delete database records. It creates a room, future downtime, staff, equipment, cases, and one assignment. Do not use patient-identifying or clinical information. Source review alone is not a live verification. The local Spring Boot build must run successfully before the collection is treated as an execution check.

