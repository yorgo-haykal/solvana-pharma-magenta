# Solvana Pharma - Architecture and Conventions

## 1. Purpose and scope

This document defines the target architecture of the Solvana Pharma Supply Chain Command Center, the conventions every team member follows, and the gaps between the current `main` branch and that target. It supports report section 8.1 c. Items marked **to confirm** are proposals the team has not yet validated.

| Item | Value |
|---|---|
| Project | Solvana Pharma - Supply Chain Command Center (ST2APR, EFREI Paris) |
| Backend package | `magenta.solvanapharma` |
| Status | Proposal for team review (Block 0) |
| Source of current state | `main` branch snapshot of 4 December 2026 |
| Related documents | Design Change Log (CHG-001 to CHG-020), UML class diagrams, OpenAPI contract |

## 2. Technology stack

| Component | Target | Current state in `main` |
|---|---|---|
| Backend | Java 21, Spring Boot 4.2.0, Maven (wrapper) | Done: Spring Boot 4.2.0, Java 21, `spring-boot-starter-webmvc`, Lombok |
| Persistence | Spring Data JPA, PostgreSQL | JPA present; H2 in-memory with `ddl-auto=create-drop` |
| Migrations | Flyway (`db/migration`) | Folder exists, no migration yet |
| Security | Spring Security, server-side sessions, CSRF protection | Not added yet |
| API documentation | OpenAPI 3 contract in `docs/api/` | Folder exists, no contract yet |
| Frontend | React 19, TypeScript, Vite, React Router, Vitest | Done: skeleton with layout, router, `apiClient`, feature folders |
| Containers | Docker Compose (database + backend + frontend) | Not added yet |
| CI | GitHub Actions: backend `./mvnw clean verify`, frontend lint, test, build | Done: `.github/workflows/ci.yml` |

## 3. Repository structure

```
solvana-pharma-magenta/
  backend/    Spring Boot application (package magenta.solvanapharma)
  frontend/   React + TypeScript application
  docs/
    api/            OpenAPI contract
    architecture/   this document and diagrams
    decisions/      architecture decision records
    diagrams/       UML class and sequence diagrams
    postman/        Postman collections
  .github/workflows/
```

## 4. Backend architecture

### 4.1 Layers

The backend uses a strict layered architecture (CHG-016: business rules move from controllers to services).

| Layer | Package | Responsibility | Must not |
|---|---|---|---|
| Controller | `controller` | HTTP mapping, request validation, DTO in/out, status codes | Contain business rules, call repositories directly |
| Service | `service` | Business rules, transactions, authorization checks, audit logging | Know about HTTP types |
| Repository | `repository` | Data access (Spring Data interfaces, queries) | Contain business rules |
| Model | `model` | JPA entities matching the UML class diagram | Be returned by controllers |
| DTO and mapper | `dto`, `mapper` | API contract objects and entity-to-DTO conversion | - |
| Enums | `enums` | Role, UserStatus, OrderStatus, ... | - |
| Exceptions | `exception` | Domain exceptions and one `@RestControllerAdvice` | - |
| Security, config | `security`, `config` | Spring Security setup, session and CSRF settings, beans | - |
| Validation | `validation` | Custom validators (for example cross-field rules) | - |
| Scheduler | `scheduler` | Periodic jobs (alerts, expiry checks) | - |

Call direction is one way: Controller -> Service -> Repository. A service may call another service; a repository is never called from a controller.

### 4.1 Layers

A request crosses security and the controller before the service applies the business rules; only repositories reach the database.

### 4.2 Domains

Code is grouped by layer (current package layout) and named by the seven domains of the UML overview: Identity, Master data, Inventory, Orders, Shipments, Quality, Monitoring. **[to confirm]** whether to switch to package-by-domain once Block 1 grows; the layer-based layout stays until the team decides.

### 4.3 Request flow

1. The client sends a JSON request with its session cookie and CSRF token.
2. Spring Security authenticates the session and checks the role.
3. The controller validates the DTO and calls the service.
4. The service applies business rules and scope checks (region, site or partner), runs inside a transaction, writes an `AuditLog` entry for sensitive actions, and uses repositories.
5. The controller maps the result to a response DTO.
6. Errors are converted to Problem Details by `ApiExceptionHandler`.

## 5. Security design (target)

- Authentication: server-side session (`JSESSIONID`, HttpOnly, SameSite) created at login; CSRF token required on every state-changing request.
- Passwords: stored only as a salted hash (`passwordHash`), never returned by the API.
- Roles (UML V1): ADMIN, REGIONAL_PLANNER, PHARMACIST, QUALITY, EXTERNAL_PARTNER (CHG-002).
- Data scope (CHG-003): regional planner -> Region, pharmacist -> Site, external partner -> BusinessPartner. QUALITY scope is **[to confirm]**.
- Authorization is enforced in the service layer, not only by URL rules.
- Audit: login, account creation, deactivation and other sensitive actions are logged with actor (optional for system actions), `entityType`, `entityId`.
- User status: PENDING, ACTIVE, INACTIVE; only ACTIVE users can log in.

## 6. Data and migrations

- All schema changes go through Flyway: `V<number>__<short_description>.sql`, never edited after merge. Numbering and ownership per block **[to confirm]**.
- `ddl-auto` is set to `validate` (or `none`) once Flyway is in place; Hibernate never creates the schema.
- Identity columns: `bigint generated by default as identity`; Java type `Long`.
- Naming: tables and columns in `snake_case`, singular table names; foreign keys `fk_<table>_<target>`; unique constraints `uq_...`.
- Types (CHG-019): `Instant` for date-times, `LocalDate` for dates, `BigDecimal` for costs, distance and scores, `Integer` for quantities, enums stored as strings.
- Integrity (CHG-017): unique and check constraints in the database, transactions in services, optimistic locking (`version`) on `StockBatch`.

## 7. API conventions **[to confirm]**

| Topic | Convention |
|---|---|
| Base path | `/api/v1` |
| Resources | plural nouns in kebab-case: `/api/v1/regions`, `/api/v1/distribution-centers` |
| JSON | camelCase fields; dates in ISO 8601 UTC |
| Verbs | GET read, POST create, PUT replace, PATCH partial update, DELETE only where deletion is allowed (otherwise deactivate) |
| Pagination | `page`, `size`, `sort` query parameters; response with content and totals |
| Responses | DTOs only; entities are never exposed |
| Errors | RFC 9457 Problem Details (`application/problem+json`) with `type`, `title`, `status`, `detail`, plus a `violations` list for validation errors |
| Contract | OpenAPI file in `docs/api/`, written before implementation for each block |

Status codes: 200 read/update, 201 create (with `Location`), 204 no content, 400 validation, 401 not authenticated, 403 not allowed or out of scope, 404 not found, 409 conflict (unique, stock, optimistic lock).

## 8. Frontend architecture

| Area | Location | Rule |
|---|---|---|
| Features | `src/features/` (identity, masterdata, inventory, orders, shipments, quality, monitoring) | One folder per domain |
| Shared components | `src/components/`, `src/layouts/` | Reusable, no domain logic |
| Routing | `src/routes/` (React Router) | One router definition |
| HTTP | `src/services/apiClient.ts` | Only place that handles session cookie and CSRF header |
| Types | `src/types/` | Match the OpenAPI contract |
| Tests | `*.test.tsx` next to the component (Vitest) | Run in CI |
| Quality | ESLint and Prettier | Enforced in CI |

## 9. Testing, CI and team workflow

| Topic | Practice |
|---|---|
| Backend tests | Unit tests for services, `@DataJpaTest` for repositories, MVC tests for controllers, security tests per role |
| Frontend tests | Component tests, API client tests |
| CI pipeline | Backend `./mvnw clean verify`; frontend lint, test, build |
| Branches | One branch per task |
| Commits | Conventional Commits |
| Merge | Pull request, review, squash merge into `main` |
| Documentation | Updated in the same pull request as the change |

## 10. Gaps between current code and target

These are alignment items for the owners of the code; they are not blockers for the documents.

| # | Item | Current | Target |
|---|---|---|---|
| 1 | Database | H2, `create-drop` | PostgreSQL + Flyway migrations |
| 2 | Security | none | Spring Security, sessions, CSRF |
| 3 | API contract | none | OpenAPI in `docs/api/` |
| 4 | Exposed objects | `UserController` returns and accepts the `User` entity | request and response DTOs |
| 5 | Role enum | ADMIN, REGIONAL_PLANNER, PHARMACIST, QUALITY, SUPPLIER, PARTNER | five roles with EXTERNAL_PARTNER (CHG-002, to confirm) |
| 6 | Date-time type | `LocalDateTime` | `Instant` (CHG-019) |
| 7 | Password field | `password` | `passwordHash` |
| 8 | Endpoint prefix | `/users` | `/api/v1/users` |
| 9 | Error handling | one handler (user not found) | Problem Details for validation, 401, 403, 409 |
| 10 | Order enums | code and SQL: AUTOMATIC, EXCEPTIONAL | team plan mentions MANUAL: align before migrations |
| 11 | Containers | none | Docker Compose |
