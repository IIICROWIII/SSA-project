# SurgiFlow Frontend

React + TypeScript + Vite web client for operating-room scheduling.

## Run with the real backend

1. Start PostgreSQL and the backend by following [backend/README.md](../backend/README.md).
2. Copy `.env.example` to `.env.local`. The example selects the real API at `http://localhost:8080/api/v1`.
3. Install dependencies and start the frontend:

```bash
npm ci
npm run dev
```

On a fresh database, the login page creates the first administrator once. The administrator can then provision accounts from **User accounts**. Each user signs in with their own email and password.

## Demo-only mock mode

Set `VITE_USE_MOCKS=true` in `.env.local` to use fictional browser-only demo accounts and data without a backend. Mock sign-in is not real authentication and must not be used to protect data.

## Screens and permissions

| Route | Screen | Access |
| --- | --- | --- |
| `/login` | Account setup or sign-in | Public |
| `/board` | OR board | Signed-in users |
| `/cases` | Case list | Signed-in users; surgeons see their cases |
| `/cases/new` | New case form | Surgeon, Scheduler |
| `/cases/:id` | Case details, proposals, cancellation, history | Signed-in users within case scope |
| `/resources` | Rooms, staff, equipment | Scheduler, Admin |
| `/audit` | Audit history | Scheduler, Admin |
| `/users` | Create and list accounts | Admin |

The backend enforces permissions again; the frontend only hides unavailable actions.
