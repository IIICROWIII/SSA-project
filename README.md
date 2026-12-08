## Project repository

[GitHub repository](https://github.com/IIICROWIII/SSA-project)

The main presentation also has a clickable repository link on its final slide.


## Run locally on Windows

### Prerequisites

- JDK 21 or newer.
- Apache Maven.
- Docker Desktop for the included PostgreSQL service (or an existing local PostgreSQL database configured for SurgiFlow).
- Node.js and npm.

### Start the backend

Open PowerShell at this folder and run in **Terminal 1**:

```powershell
Set-Location .\Source\Backend
docker compose up -d postgres
mvn spring-boot:run
```

If you already have the local PostgreSQL service running on port 5432, do not start the Docker PostgreSQL service at the same time. The API health check is `http://localhost:8080/actuator/health`.

### Start the frontend

Open a second PowerShell window at this folder and run in **Terminal 2**:

```powershell
Set-Location .\Source\Frontend
Copy-Item .env.example .env.local   # only the first time
npm ci                              # first install, or after dependency changes
npm run dev
```

Open the local URL printed by Vite, normally `http://localhost:5173`.

On a fresh database, create the first administrator from the login page, then use the admin account to create role-based accounts. Use synthetic demonstration data only; do not enter real patient information.

If Maven is not on PATH, run the installed `mvn.cmd` using its full local path.
