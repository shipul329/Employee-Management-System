# Roster — Employee Management System

A full-stack employee directory and department management application built with React, Spring Boot, Spring Security and JPA. It is designed as a practical portfolio project by Shipul Roy.

## Features

- JWT sign-in, BCrypt password hashes and API-level role-based authorization.
- Dashboard: headcount, active employees, leave status, department distribution and recently added records.
- Employee CRUD with job title, hire date, employment status, department assignment and unique email validation.
- Department CRUD with employee counts; deletion is blocked while employees are assigned.
- Search, filter, sort, client-side pagination and CSV export in the employee directory.
- Admin-managed user accounts with Administrator and Viewer roles; no public self-registration.
- Persistent H2 database, request validation, structured API errors and interactive Swagger API documentation.
- Responsive interface and backend integration tests.

## Requirements

- JDK 21 (a JDK, not just the Java runtime).
- Maven 3.9+.
- Node.js 20+ and npm.

## Run locally

There are two processes: the backend is at the repository root and the frontend is in `frontend/`.

### 1. Start the Spring Boot backend

From the repository root, set a new administrator password (at least 12 characters). This creates the administrator only when the user table is empty. Demo data is optional and consists of fictional example records.

**Windows PowerShell:**

```powershell
$env:EMS_ADMIN_EMAIL = "admin@ems.com"
$env:EMS_ADMIN_PASSWORD = "REPLACE-WITH-YOUR-OWN-PASSWORD"
$env:EMS_DEMO_DATA = "true"
mvn spring-boot:run
```

**Linux / macOS:**

```bash
export EMS_ADMIN_EMAIL="admin@ems.com"
export EMS_ADMIN_PASSWORD="REPLACE-WITH-YOUR-OWN-PASSWORD"
export EMS_DEMO_DATA=true
mvn spring-boot:run
```

Backend: http://localhost:8081

### 2. Start the React frontend

Open a second terminal:

```bash
cd frontend
npm ci
npm run dev
```

Frontend: http://localhost:5173

Sign in with your configured administrator email and password. All employee data persists in the local `data/` folder. The default JWT key is generated per backend process, so restarting the backend signs existing sessions out.

User accounts are separate from employee records. Viewers are authorized directory readers, not employee self-service users. Create additional accounts via the admin-only User accounts page.

### 3. Build and test

From the root:

```bash
mvn test
mvn clean package
cd frontend
npm ci
npm run build
npm run preview
```

The preview server proxies API requests to the local backend. The compiled frontend is in `frontend/dist/`; the backend JAR is in `target/`.

## Architecture

```
React / Vite UI
    | JSON + Authorization: Bearer <JWT>
Spring Security / JWT filter
    | authenticated principal and role checks
REST Controllers -> Services -> JPA Repositories -> H2
```

Backend controllers use request/response DTOs; database entities are never returned by the user account API. Services hold business logic and transaction boundaries.

## REST API

Public health: `GET /test`. Interactive documentation: http://localhost:8081/swagger-ui/index.html

| Method | Path | Authorization |
|---|---|---|
| POST | /api/auth/login (or /authenticate) | Public |
| GET | /api/auth/me | Signed in |
| GET | /api/employees, /api/employees/{id} | Admin or Viewer |
| POST | /api/employees | Admin |
| PUT, DELETE | /api/employees/{id} | Admin |
| GET | /api/departments, /api/departments/{id} | Admin or Viewer |
| POST | /api/departments | Admin |
| PUT, DELETE | /api/departments/{id} | Admin |
| GET, POST | /api/accounts | Admin |

Example employee JSON:

```json
{
  "name": "Sample Employee",
  "email": "sample@example.com",
  "departmentId": 1,
  "jobTitle": "Software Engineer",
  "status": "ACTIVE",
  "hireDate": "2025-01-15"
}
```

Status must be ACTIVE, ON_LEAVE, or INACTIVE. Invalid input returns 400; unauthorized requests return 401/403; missing records 404; conflicting records 409.

## Configuration

| Environment variable | Default / purpose |
|---|---|
| PORT | 8081 |
| EMS_DB_URL | jdbc:h2:file:./data/emsdb |
| EMS_DB_USER / EMS_DB_PASSWORD | sa / empty (local only) |
| EMS_ADMIN_EMAIL | admin@ems.com |
| EMS_ADMIN_PASSWORD | unset; required for initial admin creation |
| EMS_DEMO_DATA | false |
| EMS_JWT_SECRET | unset; generates an ephemeral signing key. For persistent sessions supply Base64-encoded random 32-byte key. |
| EMS_JWT_MINUTES | 60 |
| EMS_CORS_ORIGINS | http://localhost:5173,http://127.0.0.1:5173 |
| VITE_API_URL | /api (build-time frontend setting) |

## Deployment considerations

This is a working portfolio-oriented MVP, not a certified production HR system. For a real deployment use HTTPS, a reverse proxy, a managed relational database with migrations and backups, a secret manager, monitoring, update policies, login rate limiting, account lifecycle/password recovery, audit logging, and privacy controls. The embedded H2 file database and Hibernate schema update are suitable for local development rather than multi-instance production. Browser session storage holds the access token; logout removes it locally, and tokens expire after the configured lifetime.

Do not commit environment secrets or actual employee records. Old tracked .env and target outputs were removed from the working branch, but historical commits remain; rotate any real credentials previously committed. The original in-memory database was not migrated.

## Project layout

- `src/main/java/com/shipul/ems/`: Spring Boot REST API, domain, DTOs, service, JPA and security layers.
- `src/test/java/`: API and authorization integration tests.
- `frontend/src/`: React screens, API client and reusable UI.
