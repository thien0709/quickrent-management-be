# QuickRent Management Backend

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MySQL / TiDB](https://img.shields.io/badge/MySQL-8.0%20%7C%20TiDB%20Cloud-blue.svg)](https://www.mysql.com/)
[![Flyway](https://img.shields.io/badge/Flyway-11.7-cc0200.svg)](https://flywaydb.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Enterprise-grade RESTful backend & admin management portal for **QuickRent** — a peer-to-peer item rental, local delivery/transport coordination, deposit & transaction settlement, real-time notification, and AI-assisted support platform.

---

## Table of Contents

- [Key Features](#key-features)
- [Tech Stack](#tech-stack)
- [Architecture & Project Structure](#architecture--project-structure)
- [Prerequisites](#prerequisites)
- [Environment Configuration](#environment-configuration)
- [Getting Started](#getting-started)
  - [Run Locally](#run-locally)
  - [Run with Docker Compose](#run-with-docker-compose)
  - [Spring Profiles (`dev` / `prod` / `test`)](#spring-profiles-dev--prod--test)
- [API Contract & Documentation](#api-contract--documentation)
- [Security Overview](#security-overview)
- [Testing & CI](#testing--ci)
- [Branching & Contribution Workflow](#branching--contribution-workflow)
- [License](#license)

---

## Key Features

- **Authentication, RBAC & Token Revocation:** Stateless JWT authentication (`ACCESS` + `REFRESH` tokens via `nimbus-jose-jwt`), BCrypt password hashing, persistent SHA-256 `refresh_tokens` table with `POST /api/logout` and automatic revocation on password change, account block, or soft delete.
- **Item & Category Management:** Full CRUD with soft delete (`deleted_at`), dynamic multi-criteria search & bounding-box geolocation filtering via JPA `Specification`, multi-image upload backed by **Cloudinary**, and public item rating summaries (`GET /api/items/{itemId}/ratings`).
- **Financial Integrity & Double-Booking Prevention:** Server-side rental price calculation from `item.rentalPricePerHour`, overlapping time-slot validation, `@Lock(PESSIMISTIC_WRITE)` pessimistic locking during confirmation, strict state-machine enforcement (`PENDING → CONFIRMED → READY_FOR_PICKUP → RENTING → RETURNED → COMPLETED / CANCELLED / REJECTED`), payment confirmation (`PATCH /api/rental-transactions/{id}/confirm-payment`), and deposit/penalty settlement (`PATCH /api/rental-transactions/{id}/settle-deposit`).
- **Transport & Delivery Services:** Driver trip listings with strict `PATCH` workflow transitions (`confirm`, `start`, `complete`, `cancel`), package delivery requests (`rental_request_id` linkage), and passenger ride bookings with seat-limit and duplicate checks.
- **Asynchronous Notifications:** In-app notifications (`PATCH /{id}/read`, `PATCH /read-all`, `GET /unread-count`, `DELETE /{id}`) paired with asynchronous **Firebase Cloud Messaging (FCM)** push dispatch (`@Async` + `@TransactionalEventListener(AFTER_COMMIT)`) and batch cleanup of unregistered device tokens.
- **Verified Ratings & Reviews:** Ratings restricted to `COMPLETED` transactions and verified transaction participants, preventing duplicate or self-ratings, with DB-aggregated user and item averages.
- **AI Assistant:** Optional **Google Gemini** integration (`models/gemini-2.5-flash`) via `POST /api/chat-gemini`.
- **Admin Dashboard:** Server-side rendered **Thymeleaf** portal (`/admin/dashboard`) backed by `DashboardService` (`GROUP BY` monthly analytics queries) and management views for users, items, categories, rental requests, and transport services.

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Language & Runtime** | Java 21 (LTS) |
| **Framework** | Spring Boot 3.5.3 (Web, Data JPA, Security, Validation, Thymeleaf, Actuator) |
| **Database & Migrations** | MySQL 8.0 / TiDB Cloud Serverless, Flyway 11.7 (`V1`–`V3`), H2 (isolated test profile) |
| **Authentication** | Nimbus JOSE + JWT (`HS256`), Spring Security 6 (`@PreAuthorize`, `JwtPrincipal`) |
| **Object Mapping** | MapStruct 1.6.3 (0 compiler warnings) + Lombok 1.18.38 |
| **Media Storage** | Cloudinary SDK (`cloudinary-http44`) |
| **Push Notifications** | Firebase Admin SDK 9.6.0 (async after-commit, optional toggle) |
| **Generative AI** | Google GenAI SDK 1.16.0 (optional toggle) |
| **API Docs** | Springdoc OpenAPI / Swagger UI (`2.8.8`) |
| **Build, CI & Container** | Maven Wrapper (`./mvnw`), GitHub Actions CI, Multi-stage Docker & Docker Compose |

---

## Architecture & Project Structure

The codebase enforces **100% Constructor Injection** (`@RequiredArgsConstructor`), **Strict Layering** (`Controller → Service → Repository → Entity`), `spring.jpa.open-in-view=false`, and `@EntityGraph` fetch plans.

```text
src/main/java/com/bxt/quickrent_management_be/
├── common/
│   ├── dto/            # Unified ApiResponse<T> envelope
│   ├── events/         # Domain events (NotificationPushEvent)
│   ├── utils/          # EnumUtils, PaginationUtils
│   └── validation/     # Validation groups (OnCreate)
├── configs/            # Security, Async, Flyway (TiDB-compatible), OpenAPI, Cloudinary, Firebase, Gemini
├── controllers/
│   ├── client/         # 13 stateless REST APIs (/api/**)
│   └── server/         # Admin SSR Thymeleaf controllers (/admin/**)
├── dto/
│   ├── enums/          # Domain enums (Role, RentalStatus, PaymentStatus, DepositStatus, ...)
│   ├── request/        # Jakarta-validated inbound request DTOs
│   └── response/       # Outbound response DTOs & PageResponse<T>
├── entities/           # JPA entities & relational mappings
├── exception/          # BusinessException, ErrorCode catalog, GlobalExceptionHandler
├── mappers/            # MapStruct mappers (0 warnings)
├── repositories/       # Spring Data JPA repositories, @EntityGraph & Specifications
├── security/           # JwtUtils, JwtAuthenticationFilter, JwtPrincipal, SecurityUtils
└── services/           # Business service interfaces & @Transactional implementations
```

---

## Prerequisites

- **JDK 21** (required for Lombok `1.18.38` & MapStruct annotation processing)
- **MySQL 8.0+** or **TiDB Cloud Serverless** database
- **Cloudinary** account (for avatar, item, and transaction image uploads)
- *(Optional)* **Firebase Service Account JSON** (for FCM push notifications)
- *(Optional)* **Google Gemini API Key** (for `/api/chat-gemini`)

---

## Environment Configuration

All sensitive credentials are externalized via `.env` (loaded via `spring.config.import=optional:file:.env[.properties]`). Never commit `.env` or `secrets/` to version control.

1. Copy the template file:
   ```bash
   cp .env.example .env
   ```
2. Populate `.env` with your credentials:

| Variable | Required | Default | Description |
|---|---|---|---|
| `SPRING_PROFILES_ACTIVE` | No | `dev` | Active Spring profile (`dev`, `prod`, or `test`) |
| `DB_URL` | Yes | — | JDBC URL (e.g. `jdbc:mysql://localhost:3306/quickrent_management` or TiDB Cloud SSL URL) |
| `DB_USERNAME` | Yes | — | Database username |
| `DB_PASSWORD` | Yes | — | Database password |
| `JPA_DDL_AUTO` | No | `update` (`validate` in `prod`) | Hibernate DDL strategy |
| `JPA_SHOW_SQL` | No | `false` | Enable SQL logging (`true`/`false`) |
| `FLYWAY_ENABLED` | No | `true` | Enable Flyway schema migrations (`V1`–`V3`) |
| `JWT_SECRET` | Yes | — | HMAC-SHA256 signing secret (**minimum 32 characters**) |
| `APP_CORS_ALLOWED_ORIGINS` | No | `http://localhost:3000,...` | Comma-separated allowed CORS origins |
| `CLOUDINARY_CLOUD_NAME` | Yes | — | Cloudinary cloud name |
| `CLOUDINARY_API_KEY` | Yes | — | Cloudinary API key |
| `CLOUDINARY_API_SECRET` | Yes | — | Cloudinary API secret |
| `GEMINI_API_KEY` | No | `""` | Google Gemini API key (leave empty to disable AI client) |
| `GEMINI_MODEL` | No | `models/gemini-2.5-flash` | Gemini model identifier |
| `APP_FIREBASE_ENABLED` | No | `false` | Set `true` to enable Firebase Admin SDK |
| `APP_FIREBASE_CREDENTIALS_PATH` | No | `""` | Path to Firebase service account JSON (e.g. `secrets/firebase-sa.json`) |

---

## Getting Started

### Run Locally

```bash
# Ensure Java 21 is active
java -version

# Run the application (dev profile)
./mvnw spring-boot:run
```

If your system default JDK differs from Java 21, specify `JAVA_HOME` explicitly:

```bash
JAVA_HOME=/path/to/jdk-21 ./mvnw spring-boot:run
```

The server starts on `http://localhost:8080`.

### Run with Docker Compose

```bash
# Build and start in background (loads .env and mounts ./secrets read-only)
docker compose up -d --build

# Follow logs
docker compose logs -f

# Stop and remove containers
docker compose down
```

### Spring Profiles (`dev` / `prod` / `test`)

- `dev` (`application-dev.properties`): verbose app logging and flexible DDL (`update`).
- `prod` (`application-prod.properties`): enforces `spring.jpa.hibernate.ddl-auto=validate`, `spring.flyway.enabled=true`, `spring.jpa.open-in-view=false`, and hides error details/stack traces.
- `test` (`src/test/resources/application-test.properties`): isolated in-memory **H2** database (MySQL compatibility mode) requiring zero external network or secrets.

---

## API Contract & Documentation

All REST endpoints (`/api/**`) wrap responses consistently in `ApiResponse<T>`:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "Operation completed successfully",
  "data": {},
  "timestamp": "2026-12-14T08:00:00Z"
}
```

All paginated list endpoints accept `page` (default `0`) and `size` (default `10`, clamped to max `50`) and return `ApiResponse<PageResponse<T>>`.

| Endpoint | Purpose |
|---|---|
| `GET /swagger-ui.html` | Interactive Swagger UI (supports Bearer JWT authorization) |
| `GET /v3/api-docs` | OpenAPI 3.0 JSON specification |
| `GET /actuator/health` | Application & database health check |
| `GET /admin/login` | Admin portal login page |

---

## Security Overview

- **Public REST Endpoints:** `POST /api/login`, `POST /api/register`, `POST /api/refresh-token`, and read-only `GET` endpoints for public items (`/api/items/*`, `/api/items/*/images`, `/api/items/*/ratings`, `/api/items/categories/*`) and categories (`/api/categories`).
- **Protected REST Endpoints:** All other `/api/**` routes (including `GET /api/users/{id}/location` and `POST /api/logout`) require a valid `ACCESS` JWT in `Authorization: Bearer <token>`.
- **Anti-IDOR & RBAC Enforcement:**
  - Public registration always enforces `ROLE_USER`.
  - Administrative routes (`POST/PATCH/DELETE /api/categories`, `POST /api/notifications`, `GET /api/ratings`, `GET /api/transport-packages`) require `@PreAuthorize("hasRole('ADMIN')")`.
  - All user-owned or participant resources verify ownership/participation against `@AuthenticationPrincipal JwtPrincipal` via `SecurityUtils`.
- **Error Handling:** `GlobalExceptionHandler` logs unexpected exceptions internally via SLF4J and returns sanitized `ApiResponse<Void>` error payloads without exposing stack traces.

---

## Testing & CI

Tests run completely offline using the `test` profile (H2 in-memory DB) and are automatically verified on every push/PR to `main` via [`.github/workflows/ci.yml`](.github/workflows/ci.yml):

```bash
./mvnw clean test
```

---

## Branching & Contribution Workflow

This repository follows **GitHub Flow** and **Conventional Commits** (see [AGENTS.md](AGENTS.md)):

1. Branch off `main` using descriptive prefixes (`feat/...`, `fix/...`, `refactor/...`, `chore/...`, `docs/...`).
2. Keep changes scoped to a single concern and ensure `./mvnw clean test` passes with 0 warnings.
3. Open a Pull Request into `main`, review, merge, and delete the short-lived branch.

---

## License

Licensed under the [MIT License](LICENSE).
