# Solvana Pharma

## Supply Chain Command Center

An academic project developed as part of the Advanced Programming and Information Systems Modeling courses at EFREI Paris.

## Project objectives

- Centralize pharmaceutical inventory management.
- Manage orders and shipments.
- Support transport recommendations.
- Ensure product traceability and quality management.
- Provide proactive alerts and monitoring.
- Secure access through role-based authorization.

## Technology stack

| Component | Technology |
|---|---|
| Backend | Java 21, Spring Boot, Maven |
| Frontend | React, TypeScript, Vite |
| Database | PostgreSQL 17 |
| Database migrations | Flyway |
| Security | Spring Security, BCrypt, HTTP sessions, CSRF protection |
| API documentation | OpenAPI, Swagger UI |
| Monitoring | Spring Boot Actuator |
| Containerization | Docker Compose |
| Backend code quality | Checkstyle |
| Backend testing | JUnit, Mockito, Spring Boot Test, MockMvc, Spring Security Test |
| Frontend code quality | ESLint, Prettier |
| Frontend testing | Vitest, React Testing Library |
| Manual API testing | Postman |
| Continuous integration | GitHub Actions |

## Repository structure

```text
solvana-pharma-magenta/
|-- backend/
|   |-- config/checkstyle/
|   |-- src/
|   |-- pom.xml
|   |-- mvnw
|   |-- mvnw.cmd
|-- frontend/
|   |-- src/
|   |-- package.json
|   |-- vite.config.ts
|-- docs/
|   |-- api/
|   |-- architecture/
|   |-- diagrams/
|   |-- postman/
|   |   |-- solvana-authentication.postman_collection.json
|   |-- sql/
|   |   |-- seed-authentication-demo.sql
|-- .github/
|   |-- workflows/
|   |   |-- ci.yml
|-- compose.yaml
|-- .env.example
|-- .gitignore
|-- README.md
```

## Getting started

### 1. Prerequisites

- Git
- JDK 21
- Node.js 22 and npm
- Docker and Docker Compose
- IntelliJ IDEA or another suitable IDE
- Postman (optional, for manual API testing)

Maven does not need to be installed separately because the project includes the Maven Wrapper.

### 2. Clone the repository

```bash
git clone https://github.com/yorgo-haykal/solvana-pharma-magenta.git
cd solvana-pharma-magenta
```

### 3. Configure environment variables

Create a local `.env` file from `.env.example`.

On Windows (PowerShell):

```powershell
Copy-Item .env.example .env
```

On Linux or macOS:

```bash
cp .env.example .env
```

Update the local configuration:

```properties
POSTGRES_DB=solvana_pharma
POSTGRES_USER=solvana_user
POSTGRES_PASSWORD=your_local_password
POSTGRES_PORT=5432
POSTGRES_TEST_DB=solvana_pharma_test
```

Replace `your_local_password` with your own local password. Never commit `.env`.

If port 5432 is already in use, choose an available port, such as 5434.

### 4. Start PostgreSQL

From the repository root:

```bash
docker compose up -d --wait
docker compose ps
docker compose exec postgres psql -U solvana_user -d solvana_pharma -c "SELECT current_database(), current_user;"
```

PostgreSQL data is persisted using a Docker volume.

### 5. Start the backend

```bash
cd backend
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On Linux or macOS:

```bash
./mvnw spring-boot:run
```

The backend listens at http://localhost:8080.

Spring Boot imports the root `.env` file when launched from the `backend` directory. When using an IDE, set the working directory to `backend`.

Flyway applies database migrations at startup. Hibernate validates the database schema without modifying it.

### 6. Initialize authentication demo accounts

After the backend has started successfully and Flyway has initialized the development database, open another terminal at the repository root.

On Windows (PowerShell):

```powershell
Get-Content docs/sql/seed-authentication-demo.sql -Raw | docker compose exec -T postgres psql -v ON_ERROR_STOP=1 -U solvana_user -d solvana_pharma
```

On Linux or macOS:

```bash
docker compose exec -T postgres psql -v ON_ERROR_STOP=1 -U solvana_user -d solvana_pharma < docs/sql/seed-authentication-demo.sql
```

| Email | Demo password | Role | Status |
|---|---|---|---|
| admin@solvana.example | `SolvanaAdmin2026!` | ADMIN | ACTIVE |
| inactive@solvana.example | `SolvanaTest2026!` | QUALITY | INACTIVE |
| pending@solvana.example | `SolvanaTest2026!` | QUALITY | PENDING |

These are public, fictional credentials for local development only. Never run this script in production. Passwords are stored as BCrypt hashes. The script requires permission to create the `pgcrypto` extension if it is not already installed.

The script is separate from Flyway and can be rerun without creating duplicate accounts. It does not reset existing passwords or account statuses.

### 7. Start the frontend

From the repository root in a separate terminal:

```bash
cd frontend
npm ci
npm run dev
```

The frontend is available at http://localhost:5173. Vite proxies requests starting with `/api` to the backend.

### 8. API documentation and health monitoring

| Service | URL |
|---|---|
| Backend | http://localhost:8080 |
| Frontend | http://localhost:5173 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI specification | http://localhost:8080/v3/api-docs |
| Health endpoint | http://localhost:8080/actuator/health |

The Block 1 API contract is available in [`docs/api/openapi-block1.yaml`](docs/api/openapi-block1.yaml).

The temporary default Spring Security login has been replaced by application-managed session authentication. At the current implementation stage, the security configuration denies requests outside the four authentication endpoints. Swagger UI, Actuator and user-management endpoints require explicit authorization rules before they become accessible.

## Authentication and security

The backend uses server-side HTTP sessions, BCrypt password hashing and CSRF protection. Only ACTIVE accounts can authenticate. PENDING and INACTIVE accounts are rejected after successful password verification.

### Authentication endpoints

All paths below are relative to `/api/v1`.

| Method | Endpoint | Purpose | Success status |
|---|---|---|---|
| GET | `/auth/csrf` | Obtain a CSRF token | 200 |
| POST | `/auth/login` | Authenticate and establish a session | 200 |
| GET | `/auth/me` | Retrieve the authenticated user | 200 |
| POST | `/auth/logout` | Invalidate the current session | 204 |

Login request example:

```json
{
  "email": "admin@solvana.example",
  "password": "SolvanaAdmin2026!"
}
```

The login and current-user responses contain user information without password hashes.

### Session and CSRF workflow

1. Request `GET /api/v1/auth/csrf` and retain the `XSRF-TOKEN` cookie.
2. Read `headerName` and `token` from the JSON response.
3. Send `POST /api/v1/auth/login` with the JSON credentials, cookie and CSRF header (`X-XSRF-TOKEN`). Use the token returned in the JSON response, not the raw cookie value.
4. Retain the `JSESSIONID` session cookie returned by the backend.
5. Fetch a fresh CSRF token after login. The previous token is invalidated during authentication.
6. Use `GET /api/v1/auth/me` to restore the current user state, including after a page reload.
7. Include the current CSRF token and cookies in state-changing requests, including logout.
8. After logout, fetch a new CSRF token before the next login or other state-changing request.

Use the Vite `/api` proxy for local frontend integration and allow the browser to manage session cookies. Do not store passwords or session identifiers in local storage. Frontend route protection does not replace backend authorization.

The session identifier is renewed on authentication when an existing valid session is present, and the current session is invalidated on logout.

### Error responses

| Status | Meaning |
|---|---|
| 400 | Invalid request body or validation failure |
| 401 | Invalid credentials or missing authenticated session |
| 403 | Inactive or pending account with valid credentials, invalid/missing CSRF token, or denied access |

Unknown emails and incorrect passwords produce the same generic authentication error. Error responses use Problem Details.

### Current security scope

Session authentication is implemented. Full role-based authorization, resource-level data scoping, authentication audit integration and session invalidation following sensitive account changes remain part of the ongoing Identity and Security block.

## Manual API testing with Postman

1. Start PostgreSQL and the backend.
2. Initialize the demo accounts using the SQL script above.
3. Import [`docs/postman/solvana-authentication.postman_collection.json`](docs/postman/solvana-authentication.postman_collection.json) into Postman.
4. Open the collection variables and configure the local values below.

| Variable | Local value |
|---|---|
| `baseUrl` | `http://localhost:8080/api/v1` |
| `csrfHeader` | `X-XSRF-TOKEN` (updated automatically) |
| `csrfToken` | Initially empty; updated automatically |
| `adminEmail` | `admin@solvana.example` |
| `adminPassword` | Demo administrator password from the table above |
| `inactiveEmail` | `inactive@solvana.example` |
| `pendingEmail` | `pending@solvana.example` |
| `testPassword` | Demo inactive/pending password from the table above |

Clear existing localhost cookies before running the complete collection. Keep the cookie jar enabled and run requests in collection order using Collection Runner. The collection covers successful authentication, logout, unauthenticated access, incorrect credentials, disabled accounts and CSRF rejection scenarios.

The collection automatically captures CSRF tokens and checks expected HTTP statuses. Do not commit exported collections containing populated passwords, tokens or session cookies. Keep the sanitized repository copy.

## Testing and code quality

### Backend

The automated tests use a dedicated PostgreSQL database, `solvana_pharma_test`, separate from the local development database. The test profile is configured in `backend/src/test/resources/application-test.properties`.

Start PostgreSQL from the repository root, then create the test database once:

```bash
docker compose up -d --wait
docker compose exec postgres psql -U solvana_user -d solvana_pharma -c "CREATE DATABASE solvana_pharma_test;"
```

Skip the creation command if the database already exists. If you customize the database name or user, adapt the commands and environment configuration accordingly.

Flyway initializes the test schema automatically. Authentication integration tests create and clean up their own test accounts; the demo SQL script is not required for automated tests.

From `backend/`, run the complete verification:

On Windows:

```powershell
.\mvnw.cmd clean verify
```

On Linux or macOS:

```bash
./mvnw clean verify
```

This runs Checkstyle, compiles the application, executes tests and builds the application artifact.

To run only the authentication integration tests:

```powershell
.\mvnw.cmd test "-Dtest=AuthIntegrationTest"
```

On Linux or macOS:

```bash
./mvnw test -Dtest=AuthIntegrationTest
```

The authentication test suite covers user details, credential validation, account status, current-user retrieval, logout, CSRF protection and session fixation protection. MockMvc exercises the Spring MVC and security filter chain without starting a separate HTTP server.

To run Checkstyle independently:

```powershell
.\mvnw.cmd checkstyle:check
```

On Linux or macOS:

```bash
./mvnw checkstyle:check
```

The shared Checkstyle configuration is located at `backend/config/checkstyle/checkstyle.xml`.

### Frontend

From `frontend/`:

```bash
npm ci
npm run lint
npm test
npm run build
```

To run tests in watch mode:

```bash
npm run test:watch
```

## Database migration strategy

Flyway manages database schema changes. Migration files are located in `backend/src/main/resources/db/migration/`.

```text
V1__create_user_account.sql
V2__description.sql
V3__description.sql
```

- Every database schema change must be introduced through a Flyway migration.
- Never modify an existing migration that has already been applied to a shared database.
- Coordinate migration version numbers with other team members.
- Keep Hibernate schema generation set to `validate`.
- Never commit real database credentials or sensitive data.
- Keep optional local demo data separate from schema migrations.

## Continuous integration

GitHub Actions runs on pushes to `main`, Pull Requests targeting `main`, and manual triggers. The workflow contains two independent jobs.

### Backend CI

- Start a temporary PostgreSQL 17 service with the `solvana_pharma_test` database.
- Wait for the PostgreSQL health check to succeed.
- Configure Java 21 and the Maven dependency cache.
- Run `./mvnw --batch-mode clean verify`.
- Execute Checkstyle, compile the backend, run tests and build the JAR.
- Apply Flyway migrations and validate the schema when Spring integration tests initialize their application context.

### Frontend CI

- Configure Node.js 22.
- Install dependencies with `npm ci`.
- Run ESLint with `npm run lint`.
- Execute Vitest with `npm test`.
- Build the frontend with `npm run build`.

Both CI jobs must pass before a Pull Request can be merged into `main`.

The workflow is located at `.github/workflows/ci.yml`. It currently performs continuous integration, not deployment or full browser-based end-to-end testing.

## Development workflow

- Create a dedicated branch for each task.
- Associate development tasks with GitHub Issues.
- Follow Conventional Commits.
- Submit changes through Pull Requests.
- Request at least one review before merging into `main`.
- Ensure all required CI checks pass.
- Keep documentation and tests up to date.
- Never push directly to `main`.

Branch examples:

```text
feat/user-authentication
fix/stock-validation
chore/setup-ci
docs/update-architecture
```

Commit examples:

```text
feat(auth): implement session authentication
fix(inventory): prevent negative stock
chore(ci): configure PostgreSQL service
docs: update installation instructions
```

## Architecture principles

The application follows a layered backend architecture:

- Controllers handle HTTP requests and responses.
- Services implement business rules and application logic.
- Repositories handle data persistence.
- DTOs define API request and response contracts.
- Security components enforce authentication and authorization.

The frontend follows a feature-based architecture. API contracts should be defined before implementation to support parallel backend and frontend development.

## Stop the development environment

Stop the backend and frontend using `Ctrl+C`.

From the repository root:

```bash
docker compose down
```

The database volume is preserved. Avoid `docker compose down -v` unless you intentionally want to delete all local database data, including the test database.

## Current development status

| Block | Status |
|---|---|
| 0 - Project Foundations | Completed |
| 1 - Identity and Security | In progress |
| 2 - Master Data Management | Planned |
| 3 - Inventory Management | Planned |
| 4 - Order Management | Planned |
| 5 - Shipment and Transport Management | Planned |
| 6 - Traceability and Quality | Planned |
| 7 - Monitoring and Analytics | Planned |
| 8 - Advanced Features | Planned |
| 9 - Final Integration and Delivery | Planned |
