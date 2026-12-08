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
|-----------|------------|
| Backend | Java 21, Spring Boot, Maven |
| Frontend | React, TypeScript, Vite |
| Database | PostgreSQL 17 |
| Database migrations | Flyway |
| Security | Spring Security |
| API documentation | OpenAPI, Swagger UI |
| Monitoring | Spring Boot Actuator |
| Containerization | Docker Compose |
| Backend code quality | Checkstyle |
| Backend testing | JUnit, Spring Boot Test |
| Frontend code quality | ESLint, Prettier |
| Frontend testing | Vitest, React Testing Library |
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
|   |-- decisions/
|   |-- diagrams/
|   |-- postman/
|-- .github/
|   |-- workflows/
|-- compose.yaml
|-- .env.example
|-- .gitignore
|-- README.md
```

## Getting started

### 1. Prerequisites

Make sure the following tools are installed:

- Git
- JDK 21
- Node.js 22 and npm
- Docker and Docker Compose
- IntelliJ IDEA or another suitable IDE

Maven does not need to be installed separately because the project includes the Maven Wrapper.

### 2. Clone the repository

```bash
git clone https://github.com/yorgo-haykal/solvana-pharma-magenta.git
cd solvana-pharma-magenta
```

### 3. Configure environment variables

Create a local `.env` file from the provided `.env.example`.

On Windows (PowerShell):

```powershell
Copy-Item .env.example .env
```

On Linux or macOS:

```bash
cp .env.example .env
```

Update the `.env` file with your local database configuration:

```properties
POSTGRES_DB=solvana_pharma
POSTGRES_USER=solvana_user
POSTGRES_PASSWORD=your_local_password
POSTGRES_PORT=5432
```

Replace `your_local_password` with your own local password.

The `.env` file is excluded from version control and must never be committed.

If port 5432 is already used by another PostgreSQL instance, choose an available port, such as 5434.

### 4. Start PostgreSQL

From the repository root:

```bash
docker compose up -d --wait
```

Check the database container status:

```bash
docker compose ps
```

Verify the database connection:

```bash
docker compose exec postgres psql -U solvana_user -d solvana_pharma -c "SELECT current_database(), current_user;"
```

PostgreSQL data is persisted using a Docker volume.

### 5. Start the backend

Navigate to the backend directory:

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

The backend is available at:

http://localhost:8080

Spring Boot automatically imports the root `.env` file when launched from the `backend` directory.

When using an IDE, make sure the working directory is set to `backend`.

Flyway automatically applies database migrations at startup. Hibernate validates the database schema without modifying it.

### 6. Start the frontend

Open a separate terminal from the repository root:

```bash
cd frontend
npm ci
npm run dev
```

The frontend is available at:

http://localhost:5173

The Vite development server proxies requests starting with `/api` to the Spring Boot backend.

### 7. API documentation and health monitoring

| Service | URL |
|---------|-----|
| Backend | http://localhost:8080 |
| Frontend | http://localhost:5173 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI specification | http://localhost:8080/v3/api-docs |
| Health endpoint | http://localhost:8080/actuator/health |

The expected health endpoint response is:

```json
{
  "status": "UP"
}
```

During the project foundation phase, Spring Security uses its default authentication configuration.

The default username is `user`, and the generated password is displayed in the backend startup logs.

This temporary configuration will be replaced by the application's authentication and role-based authorization mechanisms during Block 1.

## Testing and code quality

### Backend

Make sure PostgreSQL is running before executing the backend tests.

From the `backend` directory:

On Windows:

```powershell
.\mvnw.cmd clean verify
```

On Linux or macOS:

```bash
./mvnw clean verify
```

This command runs Checkstyle, compiles the application, executes the tests and builds the application artifact.

To run Checkstyle independently:

```powershell
.\mvnw.cmd checkstyle:check
```

On Linux or macOS:

```bash
./mvnw checkstyle:check
```

The shared Checkstyle configuration is located at:

`backend/config/checkstyle/checkstyle.xml`

### Frontend

From the `frontend` directory:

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

Flyway manages database schema changes.

Migration files are located in:

`backend/src/main/resources/db/migration/`

Migration naming convention:

```text
V1__create_user_account.sql
V2__description.sql
V3__description.sql
```

Rules:

- Every database schema change must be introduced through a Flyway migration.
- Never modify an existing migration that has already been applied to a shared database.
- Coordinate migration version numbers with other team members.
- Keep Hibernate schema generation set to `validate`.
- Never commit database credentials or sensitive data.

## Continuous integration

GitHub Actions runs the CI workflow on pushes to `main`, Pull Requests targeting `main`, and manual triggers.

The workflow contains two independent jobs.

### Backend CI

- Start a temporary PostgreSQL 17 service.
- Configure Java 21 and Maven.
- Execute Checkstyle.
- Compile the backend.
- Apply and validate database migrations.
- Execute backend tests.
- Build the application artifact.

### Frontend CI

- Configure Node.js 22.
- Install dependencies.
- Run ESLint.
- Execute frontend tests with Vitest.
- Build the frontend application.

Both CI jobs must pass before a Pull Request can be merged into `main`.

The workflow configuration is located at:

`.github/workflows/ci.yml`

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

The frontend follows a feature-based architecture.

API contracts should be defined before implementation to support parallel backend and frontend development.

## Stop the development environment

Stop the backend and frontend using `Ctrl+C`.

From the repository root, stop PostgreSQL:

```bash
docker compose down
```

The database volume is preserved.

Avoid using `docker compose down -v` unless you intentionally want to delete all local database data.

## Current development status

| Block | Status |
|-------|--------|
| 0 - Project Foundations | In progress |
| 1 - Identity and Security | In progress |
| 2 - Master Data Management | Planned |
| 3 - Inventory Management | Planned |
| 4 - Order Management | Planned |
| 5 - Shipment and Transport Management | Planned |
| 6 - Traceability and Quality | Planned |
| 7 - Monitoring and Analytics | Planned |
| 8 - Advanced Features | Planned |
| 9 - Final Integration and Delivery | Planned |