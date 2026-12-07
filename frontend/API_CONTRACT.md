# SurgiFlow frontend and backend API contract

The UI can run against mock data (`src/api/mockApi.ts`) or the Spring Boot API (`src/api/httpApi.ts`). The HTTP adapter sends the signed-in user's bearer token on protected requests.

Base URL: `http://localhost:8080/api/v1`

## Account setup and authentication

Users are stored in PostgreSQL `application_users`. Passwords are stored only as BCrypt hashes. On a fresh database, `GET /auth/bootstrap-state` returns `{ "required": true }`. Create the first administrator once through `POST /auth/bootstrap` with `{ "name", "email", "password" }`. Passwords must be at least 12 characters and include uppercase and lowercase letters, a number, and a symbol. Bootstrap is disabled after the first account is created.

`POST /auth/login` accepts `{ "email", "password" }` and returns `{ "user", "token", "expiresAt" }`. Session tokens are random, expire after 8 hours, and only their SHA-256 hashes are stored. Send the token using `Authorization: Bearer <token>`. `POST /auth/logout` revokes the session. Administrators can list accounts with `GET /auth/users` and create accounts with `POST /auth/users` using `{ "name", "email", "password", "role", "staffId?" }`. Clinical roles must link to a matching active staff member. Roles: `ADMIN`, `SCHEDULER`, `SURGEON`, `ANESTHESIA`, `NURSE`.

## API routes

All `/api/v1/**` endpoints require an active bearer session, except bootstrap state, bootstrap, and login. The server enforces role checks independently of the UI.

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| GET | `/auth/bootstrap-state` | Public | Check whether the first admin must be created |
| POST | `/auth/bootstrap` | Public, once | Create the first admin account |
| POST | `/auth/login` | Public | Sign in with email and password |
| POST | `/auth/logout` | Signed-in users | Revoke current session |
| GET/POST | `/auth/users` | ADMIN | List and create accounts |
| GET | `/ui/cases` | Signed-in; surgeons see own cases | List cases |
| GET | `/ui/cases/{id}` | Signed-in; surgeons see own cases | Get case details |
| POST | `/ui/cases` | SURGEON, SCHEDULER | Submit a case |
| POST | `/ui/cases/{id}/cancel` | SCHEDULER, owning SURGEON | Cancel with required reason |
| GET | `/cases/{id}/schedule-candidates` | SCHEDULER | Generate ranked proposals |
| POST | `/schedule-assignments` | SCHEDULER | Recheck and approve a room/time |
| GET | `/assignments?date=YYYY-MM-DD` | Signed-in users | List active assignments |
| GET | `/resources` | SCHEDULER, ADMIN | Full resource-management view |
| GET | `/ui/resources` | Signed-in users | Operational resource summary for the board and case forms |
| GET | `/operating-rooms`, `/staff-members`, `/equipment-items` | SCHEDULER, ADMIN | Read resource collections |
| POST | `/operating-rooms`, `/staff-members`, `/equipment-items` | ADMIN | Register a room, staff member, or equipment item |
| GET | `/audit?entityId=` | SCHEDULER, ADMIN | Read audit history |

## Scheduling scope

Candidate checks include room capability and activity, room downtime, existing room bookings and turnover, a qualified surgeon, anesthesiologist and nurse, staff conflicts, and requested equipment. The backend does not yet model staff shift calendars, leave, or working-hour rules. Approval locks selected staff and equipment, then repeats conflict checks before writing. Scores compare room load and earlier times for urgent cases; proposals remain subject to human approval.

## Error responses

Errors use Spring Problem Details. Common statuses are `400` invalid input, `401` missing/expired session or invalid credentials, `403` role/scope denied, `404` missing case/resource, and `409` conflicting lifecycle or scheduling state. Validation responses can include an `errors` object keyed by field name.
