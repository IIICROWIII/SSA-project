# SurgiFlow API verification preflight — 2026-12-08

- Source reference: GitHub main at 4d0d476c81bae6b9e98d46cd186692a7c0cc840d.
- Runtime: Windows, HTTP API at localhost:8080. The responding build's commit was unavailable. The source SHA above is the reference for expectations, not a verified runtime build identifier.
- Method: Three read-only curl probes. Response bodies for protected endpoints were discarded. No credentials or write requests were sent.

| Probe | Expected on source reference | Actual | Result |
|---|---|---|---|
| GET /actuator/health | HTTP 200, status UP | HTTP 200, status UP | PASS |
| GET /api/v1/auth/bootstrap-state | HTTP 200, boolean required | HTTP 404 | FAIL |
| GET /api/v1/ui/cases without a session | HTTP 401, UNAUTHENTICATED | HTTP 200 | FAIL |

Preflight: 1 passed, 2 failed, 0 skipped. The two discrepancies indicate that the responding service does not match the reviewed authentication behavior.

Postman runner: 0 passed, 0 failed, 44 not run. The runtime did not match the reviewed source and the database was not confirmed disposable. Bootstrap, session handling, role restrictions, fixture setup, case lifecycle, proposals, assignment approval and listing, conflicts, and audit access all require execution against a matching build and isolated development database. Prior verification documents retain their historical results.
