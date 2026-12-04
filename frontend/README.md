# SurgiFlow – Frontend

React + TypeScript + Vite web client for SurgiFlow (operating room scheduling).
Owner: Abed Alazez Al Mohamad (UX/UI Designer, Frontend Developer).

## Run

```bash
cd frontend
npm install
npm run dev        # http://localhost:5173
```

By default the app uses **demo data inside the browser** (no backend needed). Pick any demo account on the login screen.
Use "Reset demo data" in the sidebar to start over.

### Connect to the real backend

Create `frontend/.env.local`:

```
VITE_USE_MOCKS=false
VITE_API_URL=http://localhost:8080/api/v1
```

The backend must follow [API_CONTRACT.md](API_CONTRACT.md) and allow CORS from `http://localhost:5173`.

## Screens

| Route | Screen | Who |
|---|---|---|
| `/login` | Demo account sign-in | everyone |
| `/board` | OR board: rooms × hours timeline, KPIs, cases waiting for the day | everyone |
| `/cases` | Case list with status filter and search | everyone |
| `/cases/new` | New case form with field-level validation | Surgeon, Scheduler |
| `/cases/:id` | Case details, ranked proposals, approve, cancel, case history | approve: Scheduler |
| `/resources` | Rooms, staff, equipment | Scheduler, Admin |
| `/audit` | Full audit history | everyone |

## Structure

```
src/
  types.ts                 domain types (mirror backend entities)
  api/types.ts             SurgiFlowApi interface + ApiError + session
  api/mockApi.ts           fake backend in the browser (localStorage, shared between tabs)
  api/httpApi.ts           real REST adapter (fetch)
  api/index.ts             picks mock or http from env
  scheduling/mockScheduler.ts  mock proposal engine (hard rules + scoring) used only by mockApi
  mocks/fixtures.ts        synthetic seed data (fictional names, no real patient data)
  auth/AuthContext.tsx     login state + role permissions
  components/              layout + shared UI (badges, loading/error/empty states)
  pages/                   one file per screen
  utils/                   time helpers, data-loading hooks
```

Design patterns on the frontend: **Adapter / Ports-and-Adapters** (screens depend on `SurgiFlowApi`, not on
fetch or mock data), **Strategy + Specification** inside the mock scheduler, **Provider (Context)** for the session.

## Demo script (≈60 s)

1. Sign in as **Nur Yilmaz (OR Scheduler)** → OR board for Mon 07 Dec 2026.
2. Click **SC-1005 Lumbar discectomy** (urgent) → **Find available slots** → read the score reasons → **Approve**.
3. Back on the board the case appears in OR-4 with its turnover buffer.
4. Conflict demo: open **SC-1006** in two tabs, create a second cardiac case, approve the same OR-2 slot in
   one tab, then approve in the other → "Slot is no longer free" (stale proposal rejected).
5. Sign in as **Dr. Elif Kaya (Surgeon)** → no approve button, no Resources page (role checks).
6. **Audit history** shows every change with actor and time.
