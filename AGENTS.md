# AGENTS.md — QuickRent Management Backend

This document defines the mandatory engineering standards, coding conventions, testing workflow, and Git commit rules for all human and AI contributors working on **QuickRent Management BE** (`Java 21` · `Spring Boot 3.5.3` · `MySQL 8 / TiDB Cloud` · `MapStruct` · `Lombok`).

---

## 1. Environment & Build Commands

- **Target JDK:** Java 21 (required by `pom.xml` and Lombok `1.18.38`).
  - If the host machine defaults to a different JDK (e.g., JDK 27), explicitly set `JAVA_HOME` to a JDK 21 installation before invoking Maven.
- **Standard commands:**
  - Compile: `./mvnw test-compile`
  - Run tests: `./mvnw test`
  - Clean build & test: `./mvnw clean test`
- **Secret protection:** Never commit `.env`, `secrets/`, or any `*firebase*.json` / `*service-account*.json` files.

---

## 2. Coding Conventions

### 2.1. Dependency Injection & Strict Layering
- **100% Constructor Injection:** Always use `@RequiredArgsConstructor` with `private final` fields. **`@Autowired` field injection is strictly forbidden** in new or refactored code.
- **Strict Layering:** `Controller` → `Service` → `Repository`. Controllers must **never** inject or call any `Repository` directly.
- **Transaction Boundaries:** Apply `@Transactional(readOnly = true)` for read operations and `@Transactional` for write operations at the `Service` layer (not in Controllers).

### 2.2. REST API & Response Contract
- **RESTful URL Naming:** Use plural nouns for resources and avoid CRUD verbs in paths:
  - Standard CRUD: `GET /api/ratings`, `GET /api/ratings/{id}`, `POST /api/ratings`, `PATCH /api/ratings/{id}`, `DELETE /api/ratings/{id}`.
  - State transitions: `PATCH /api/{resource}/{id}/{action}` (e.g., `PATCH /api/rental-requests/{id}/confirm`).
- **Typed & Unified Responses:**
  - Never return `ResponseEntity<?>` (always specify explicit generic types so Swagger/OpenAPI generates accurate schemas).
  - Never expose JPA Entities directly from REST Controllers; always map to DTOs in `dto.response`.
  - Wrap REST responses consistently in `ApiResponse<T>`:
    ```json
    {
      "success": true,
      "code": "SUCCESS",
      "message": "Operation completed successfully",
      "data": {},
      "timestamp": "2026-12-14T08:00:00Z"
    }
    ```
- **Unified Pagination:** All list endpoints must return `PageResponse<T>` with query parameters `page` (default `0`) and `size` (default `10`, capped at max `50`–`100`).

### 2.3. Validation & Error Handling
- **Input Validation:** Annotate all request body/part parameters with `@Valid` and declare Jakarta Validation constraints (`@NotNull`, `@NotBlank`, `@Positive`, `@Min`, `@Max`, `@Email`, `@Size`) on Request DTOs.
- **Safe Enum Parsing:** Never call unchecked `Enum.valueOf(...)` on user input. Always use a safe parser (e.g., `EnumUtils.parseOrThrow(Class<E>, String, ErrorCode)`) that throws `BusinessException` with HTTP `400`.
- **Domain Exceptions:** Throw `BusinessException(ErrorCode, detailMessage)` using the accurate domain-specific `ErrorCode`. Throwing raw `RuntimeException` is forbidden.
- **Centralized Exception Handling:** `GlobalExceptionHandler` must handle:
  - `BusinessException` → mapped `ErrorCode` HTTP status
  - `MethodArgumentNotValidException` → `400 Bad Request`
  - `IllegalArgumentException`, `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException`, `MissingServletRequestParameterException` → `400 Bad Request`
  - `AccessDeniedException` / `AuthorizationDeniedException` → `403 Forbidden`
  - `DataIntegrityViolationException` → `409 Conflict`
  - `MaxUploadSizeExceededException` → `413 Payload Too Large`
  - `Exception` → `500 Internal Server Error` (log full exception via SLF4J; **never** expose stack traces in JSON responses)

### 2.4. Database & Entity Design
- **Auditing:** Use `BaseAuditableEntity` (`@MappedSuperclass` with `@CreatedDate` / `@LastModifiedDate`) instead of manually setting `Instant.now()` across services.
- **Soft Delete:** Historical entities (`User`, `Item`) must use soft deletion via `deleted_at` (`DATETIME(6)`), and read queries must filter `deleted_at IS NULL`.
- **Schema Migrations:** Manage all schema changes via **Flyway** (`src/main/resources/db/migration/V{n}__{description}.sql`). In production, use `spring.jpa.hibernate.ddl-auto=validate` (never `update` or `create-drop`).
- **Connection Hygiene:** Keep `spring.jpa.open-in-view=false` to surface lazy-loading / N+1 issues early and prevent holding DB connections during view/JSON serialization.

### 2.5. Security & Authorization
- **Authenticated Identity:** Always obtain the acting user's identity from `@AuthenticationPrincipal JwtPrincipal`. Never trust `userId`, `ownerId`, `raterId`, or `senderId` supplied in request bodies.
- **Object-Level Authorization (Anti-IDOR):** Every read/update/delete endpoint on private or user-owned resources must verify resource ownership or `ROLE_ADMIN` (`@PreAuthorize("hasRole('ADMIN')")`).
- **Externalized Config:** Configure CORS via `app.cors.allowed-origins` and all secrets (`DB_*`, `JWT_SECRET`, `CLOUDINARY_*`, `GEMINI_*`, `APP_FIREBASE_*`) via environment variables / `.env`.

### 2.6. MapStruct & Logging
- **MapStruct Zero Warnings:** Maintain `0` MapStruct compiler warnings (`unmappedTargetPolicy = ReportingPolicy.IGNORE` or explicit `@Mapping(target = "...", ignore = true)`).
- **Structured Logging:** Always use Lombok `@Slf4j` (`log.info`, `log.warn`, `log.error`, `log.debug`). **`System.out`, `System.err`, and `e.printStackTrace()` are strictly forbidden.**

---

## 3. Autonomous Testing & Self-Fix Workflow

Every task that modifies application logic, fixes a bug, or introduces a feature **must** follow this closed-loop workflow before completion:

1. **Write Unit Tests Automatically:**
   - Add or update **JUnit 5 + Mockito** unit tests under `src/test/java/com/bxt/quickrent_management_be/` mirroring the production package structure (`services/`, `controllers/`).
   - Cover:
     - Happy path behavior and expected state transitions
     - Validation failures and invalid enum/input edge cases
     - Authorization / IDOR denial cases (`INSUFFICIENT_PERMISSIONS`)
     - Not-found / conflict business exceptions
   - Use `MockMvc` + Spring Security Test when testing controller routes, validation, and `@PreAuthorize` rules.
2. **Run `./mvnw test` and Auto-Fix:**
   - Execute `./mvnw test` (with Java 21) after every logical change.
   - If compilation fails, MapStruct emits warnings on touched mappers, or any test fails:
     1. Read the full error/failure stack trace.
     2. Diagnose and fix the root cause in production code (or test setup if the test expectation was faulty).
     3. **Never** delete, disable (`@Disabled`), or weaken assertions just to make tests pass.
     4. Re-run `./mvnw test` until **all tests pass (`Failures: 0, Errors: 0`, `BUILD SUCCESS`)**.

---

## 4. Git Workflow & Automated English Commits

Follow **GitHub Flow** and **Conventional Commits**:

1. **Branching:**
   - Create a focused, short-lived branch from `main` for each phase or task using prefixes:
     - `fix/<short-description>`
     - `feat/<short-description>`
     - `refactor/<short-description>`
     - `chore/<short-description>`
     - `docs/<short-description>`
   - Delete the branch after its Pull Request is merged into `main`.
2. **Pre-Commit Verification Gate:**
   - Confirm `./mvnw test` passed with `BUILD SUCCESS`.
   - Run `git status` and `git diff --stat` to verify only intended files are modified and no secrets (`.env`, `secrets/`) are staged.
3. **Automated English Commit Rules:**
   - Commit messages **must be written in English** following Conventional Commits:
     ```text
     <type>(<scope>): <imperative lowercase summary>
     ```
   - Allowed `<type>` values: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `perf`, `style`.
   - Keep the subject line concise (≤ 72 characters), imperative mood, no trailing period.
   - Examples:
     - `fix(transport): compare TransportStatus enum directly instead of String`
     - `feat(rental): calculate rental total price on server and validate overlaps`
     - `test(rental): add unit tests for RentalRequestServiceImpl workflows`
     - `refactor(di): convert field injection to constructor injection in services`
   - Perform atomic commits per logical unit of work once tests pass. Do **not** force-push or amend already pushed shared history.
