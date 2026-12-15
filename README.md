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
- [System Architecture](#system-architecture)
- [Project Structure & Folder Interactions](#project-structure--folder-interactions)
- [Core Multi-Actor Data Flows](#core-multi-actor-data-flows)
  - [1. End-to-End Rental & Settlement Flow](#1-end-to-end-rental--settlement-flow)
  - [2. Authentication & Refresh Token Revocation Flow](#2-authentication--refresh-token-revocation-flow)
  - [3. Transport & Delivery Coordination Flow](#3-transport--delivery-coordination-flow)
- [Third-Party Service Integrations](#third-party-service-integrations)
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

## System Architecture

QuickRent Backend follows a **Strict Layered Monolith** with dual Spring Security filter chains (Stateless JWT for `/api/**` and Session Form Login for `/admin/**`), event-driven asynchronous push delivery, and isolated persistence boundaries (`spring.jpa.open-in-view=false`).

```mermaid
flowchart TB
    subgraph Clients["Clients & Actors"]
        Mobile["Mobile / Web Client (Renter, Owner, Driver, Passenger)"]
        AdminBrowser["Admin Browser (/admin/**)"]
    end

    subgraph Security["Security & Cross-Cutting Layer"]
        JwtFilter["JwtAuthenticationFilter (/api/** Stateless JWT)"]
        AdminAuth["Form Login Session (/admin/** ROLE_ADMIN)"]
        ExHandler["GlobalExceptionHandler (ApiResponse Error Envelope)"]
    end

    subgraph Presentation["Controller Layer"]
        RestApi["controllers/client (13 REST Controllers -> ApiResponse)"]
        AdminMvc["controllers/server (5 Thymeleaf SSR Controllers)"]
    end

    subgraph Business["Service & Mapping Layer"]
        Services["services/impl (@Transactional Business Logic + Anti-IDOR)"]
        Mappers["mappers (MapStruct DTO <-> Entity)"]
        EventBus["Spring ApplicationEventPublisher (NotificationPushEvent)"]
        AsyncListener["NotificationPushEventListener (@Async + AFTER_COMMIT)"]
    end

    subgraph Persistence["Persistence Layer (open-in-view=false)"]
        Repos["repositories (Spring Data JPA + @EntityGraph + PESSIMISTIC_WRITE)"]
        Flyway["FlywayConfig (V1-V3 Schema Migrations)"]
    end

    subgraph External["Database & Third-Party Services"]
        DB[("MySQL 8 / TiDB Cloud Serverless")]
        Cloudinary["Cloudinary (Media CDN)"]
        FCM["Firebase Cloud Messaging (Push)"]
        Gemini["Google Gemini API (AI Chat)"]
    end

    Mobile -->|"HTTPS + Bearer JWT"| JwtFilter --> RestApi
    AdminBrowser -->|"HTTPS + Session Cookie"| AdminAuth --> AdminMvc
    RestApi -.->|"Exception"| ExHandler
    RestApi --> Services
    AdminMvc --> Services
    Services <--> Mappers
    Services --> Repos
    Repos --> DB
    Flyway -.->|"Startup DDL"| DB

    Services -->|"MultipartFile Upload"| Cloudinary
    Services -->|"Prompt"| Gemini
    Services -->|"Persist Notification + Publish Event"| EventBus
    EventBus -->|"After DB Commit"| AsyncListener -->|"Multicast Push (500/batch)"| FCM
```

---

## Project Structure & Folder Interactions

The codebase enforces **100% Constructor Injection** (`@RequiredArgsConstructor`), **Strict Layering** (`Controller → Service → Repository → Entity`), `spring.jpa.open-in-view=false`, and `@EntityGraph` fetch plans.

```text
src/main/java/com/bxt/quickrent_management_be/
├── common/
│   ├── dto/            # Unified ApiResponse<T> envelope
│   ├── events/         # Domain events (NotificationPushEvent)
│   ├── utils/          # EnumUtils (safe enum parsing), PaginationUtils (page/size clamping)
│   └── validation/     # Validation groups (OnCreate)
├── configs/            # Security, Async, Flyway (TiDB-compatible), OpenAPI, Cloudinary, Firebase, Gemini
├── controllers/
│   ├── client/         # 13 stateless REST controllers (/api/**)
│   └── server/         # 5 Admin SSR Thymeleaf controllers (/admin/**)
├── dto/
│   ├── enums/          # Domain enums (Role, RentalStatus, PaymentStatus, DepositStatus, ...)
│   ├── request/        # Jakarta-validated inbound request payloads
│   └── response/       # Outbound response DTOs & PageResponse<T>
├── entities/           # JPA entities & relational mappings (never exposed directly by REST APIs)
├── exception/          # BusinessException, ErrorCode catalog, GlobalExceptionHandler
├── mappers/            # MapStruct mappers (0 compiler warnings)
├── repositories/       # Spring Data JPA repositories, @EntityGraph, Pessimistic Locks & Specifications
├── security/
│   ├── filters/        # JwtAuthenticationFilter (parses Bearer ACCESS JWT -> JwtPrincipal)
│   └── utils/          # JwtUtils (HS256 sign/verify/SHA-256 hash), SecurityUtils (Anti-IDOR checks)
└── services/
    └── impl/           # Business service interfaces & @Transactional implementations
```

### How Folders Exchange Data

```mermaid
flowchart LR
    Req["dto/request (@Valid / @Validated)"] --> Ctrl["controllers/client"]
    Jwt["security (JwtPrincipal)"] --> Ctrl
    Ctrl --> Svc["services/impl (@Transactional)"]
    Svc --> Sec["security/utils (SecurityUtils Anti-IDOR)"]
    Svc <--> Map["mappers (MapStruct)"]
    Svc --> Repo["repositories (@EntityGraph / Spec)"]
    Repo <--> Ent["entities (JPA)"]
    Map --> Res["dto/response (DTO / PageResponse)"]
    Res --> Ctrl --> Env["common/dto (ApiResponse)"]
    Svc -.->|"throws BusinessException"| Exc["exception (GlobalExceptionHandler)"]
    Svc -.->|"publishes"| Evt["common/events (NotificationPushEvent)"]
```

| Package | Responsibility | Consumes | Produces |
|---|---|---|---|
| `security/` | Parses & verifies JWTs, extracts `JwtPrincipal(userId, username, role)`, enforces Anti-IDOR (`SecurityUtils`) | `Authorization` header | `JwtPrincipal`, `SecurityContext` |
| `controllers/client/` | HTTP routing, `@Valid`/`@Validated(OnCreate.class)`, pagination clamping (`PaginationUtils`), wrapping responses | `dto/request`, `JwtPrincipal` | `ResponseEntity<ApiResponse<T>>` |
| `controllers/server/` | Admin SSR pages (`/admin/**`) rendering Thymeleaf templates (zero direct Repository access) | Form models, `Principal` | Thymeleaf view names + model attributes |
| `services/impl/` | Core business rules, server-side pricing, state machines, transaction boundaries, external SDK calls | `dto/request`, `JwtPrincipal`, `entities` | `dto/response`, `PageResponse<T>`, `NotificationPushEvent` |
| `mappers/` | Compile-time MapStruct conversion between DTOs and JPA Entities | `dto/request` / `entities` | `entities` / `dto/response` |
| `repositories/` | SQL/JPQL queries, `Specification` filters, `@EntityGraph` eager plans, `@Lock(PESSIMISTIC_WRITE)` | `entities`, `Pageable`, `Specification` | Managed `entities`, `Page<Entity>`, aggregates |
| `common/` | Cross-cutting envelope (`ApiResponse`), domain events, safe enum/pagination utils, validation groups | Any layer | Standardized envelopes, safe primitives |
| `exception/` | Centralized exception translation (`BusinessException`, validation, 403/404/405/409/413/500) | Thrown exceptions | Sanitized `ApiResponse<Void>` |

---

## Core Multi-Actor Data Flows

### 1. End-to-End Rental & Settlement Flow

All financial calculations (`totalPrice`), slot-overlap checks, and state transitions are enforced exclusively on the Backend.

```mermaid
sequenceDiagram
    actor Renter
    actor Owner
    participant API as Backend API & Services
    participant DB as MySQL / TiDB
    participant Cloud as Cloudinary
    participant FCM as Firebase FCM (Async)

    Renter->>API: POST /api/rental-requests (itemId, startTime, endTime, paymentMethod)
    API->>DB: Verify item active/not deleted & check slot overlap
    Note over API: Compute totalPrice = ceil(hours) * item.rentalPricePerHour
    API->>DB: Save RentalRequest (PENDING) + Notification
    API-->>Renter: 201 Created (ApiResponse<RentalRequestResponse>)
    API--)FCM: [AFTER_COMMIT @Async] Push new request alert to Owner

    Owner->>API: PATCH /api/rental-requests/{id}/confirm
    API->>DB: SELECT Item FOR UPDATE (PESSIMISTIC_WRITE)
    API->>DB: Re-check overlap, update CONFIRMED, reject conflicting PENDING
    API->>DB: Create RentalTransaction (PENDING, depositStatus=HELD)
    API-->>Owner: 200 OK (CONFIRMED)
    API--)FCM: [AFTER_COMMIT @Async] Push confirmation to Renter

    Owner->>API: POST /api/rental-transactions/{txId}/images (PICKUP)
    API->>Cloud: Upload pickup evidence photos
    Cloud-->>API: Return HTTPS image URLs
    API->>DB: Save TransactionsImage + move request -> READY_FOR_PICKUP
    API--)FCM: [AFTER_COMMIT @Async] Notify Renter ready for pickup

    Renter->>API: PATCH /api/rental-requests/{id}/start
    API->>DB: Update status -> RENTING
    Renter->>API: POST /api/rental-transactions/{txId}/images (RETURN)
    API->>Cloud: Upload return evidence photos
    API->>DB: Save TransactionsImage + move request -> RETURNED

    Owner->>API: PATCH /api/rental-transactions/{txId}/confirm-payment (PAID)
    Owner->>API: PATCH /api/rental-transactions/{txId}/settle-deposit (REFUNDED / PARTIALLY_REFUNDED / FORFEITED)
    Owner->>API: PATCH /api/rental-requests/{id}/complete
    API->>DB: Verify paymentStatus == PAID, update status -> COMPLETED
    API--)FCM: [AFTER_COMMIT @Async] Notify Renter completed

    Renter->>API: POST /api/ratings (transactionType=RENTAL, score 1-5)
    API->>DB: Verify COMPLETED & participant, save Rating linked to Item
```

### 2. Authentication & Refresh Token Revocation Flow

```mermaid
sequenceDiagram
    actor Client
    participant API as ApiUserController / AuthService
    participant DB as users & refresh_tokens

    Client->>API: POST /api/login (username, password)
    API->>DB: Find active & non-deleted User, verify BCrypt password
    API->>DB: Insert SHA-256(refreshToken) into refresh_tokens (revoked=false)
    API-->>Client: 200 OK (accessToken + refreshToken)

    Client->>API: POST /api/refresh-token (Authorization: Bearer refreshToken)
    API->>DB: Verify JWT signature + hash exists + revoked=false + not expired + user active
    API-->>Client: 200 OK (new accessToken)

    Client->>API: POST /api/logout (Bearer accessToken + optional refreshToken)
    API->>DB: Set revoked=true (specific token or all user tokens)
    Note over API,DB: Password change, account block, or soft delete also revokes all active tokens
    API-->>Client: 200 OK (Logged out)
```

### 3. Transport & Delivery Coordination Flow

- **Driver** creates a trip (`POST /api/transport-services`, `driverId` enforced from JWT) in `PENDING` status.
- **Passengers** book seats (`POST /api/transport-passengers` or `/book`) with server-side seat capacity (`availableSeat`) and duplicate-booking validation; **Senders** attach packages (`POST /api/transport-packages` or `/request-delivery`) optionally linked to a `rentalRequestId` for item delivery between **Owner** and **Renter**.
- **Driver** drives the trip lifecycle strictly via `PATCH` transitions: `PENDING → CONFIRMED` (requires ≥ 1 booking) `→ IN_PROGRESS → COMPLETED` (or `CANCELLED`). Every state change persists in-app notifications and dispatches async FCM updates to all booked passengers and package senders.

---

## Third-Party Service Integrations

```mermaid
flowchart LR
    Backend["QuickRent Backend (Spring Boot 3.5)"]

    Backend <-->|"JDBC / TLS (HikariCP + Flyway V1-V3)"| DB[("MySQL 8 / TiDB Cloud")]
    Backend <-->|"HTTPS Multipart Upload -> CDN URLs"| Cloudinary["Cloudinary"]
    Backend -->|"HTTPS Multicast Push (@Async AFTER_COMMIT)"| FCM["Firebase Cloud Messaging"]
    Backend <-->|"HTTPS Prompt / Response (GenAI SDK)"| Gemini["Google Gemini AI"]
```

| Service | Integration Point | Communication Mode | Data Sent Out | Data Stored / Returned | Failure & Toggle Strategy |
|---|---|---|---|---|---|
| **MySQL 8 / TiDB Cloud** | `FlywayConfig`, Spring Data JPA (`HikariCP`) | Sync JDBC over TLS | SQL queries, `PESSIMISTIC_WRITE` locks, Flyway `V1`–`V3` DDL | Normalized relational entities (`users`, `items`, `rental_requests`, `rental_transactions`, `refresh_tokens`, `transport_*`, `ratings`, `notifications`) | `FlywayConfig` ensures TiDB-compatible `flyway_schema_history`; `test` profile swaps to H2 in-memory |
| **Cloudinary** | `CloudinaryConfig`, `CloudinaryServiceImpl` | Sync HTTPS (`cloudinary-http44`) | `MultipartFile` binaries (avatars, category icons, item galleries, `PICKUP`/`RETURN` evidence) | Returned `secure_url` persisted in DB (`avatar_url`, `image_primary`, `item_images`, `transactions_images`) | Permission & state validation runs **before** uploading to avoid orphan files |
| **Firebase Cloud Messaging (FCM)** | `FirebaseAdminConfig`, `NotificationPushServiceImpl`, `NotificationPushEventListener` | **Async** HTTPS (`@Async("fcmTaskExecutor")` + `@TransactionalEventListener(AFTER_COMMIT)`) | Multicast payloads (`notification_type`, `title`, `message`, `reference_type`, `reference_id`) in chunks of 500 device tokens | Collects `UNREGISTERED` token errors and cleans up in **1 batch query** (`deleteByUserIdAndFcmTokenIn`) | Controlled by `APP_FIREBASE_ENABLED`; disabled gracefully when `false`, never blocks DB transactions |
| **Google Gemini AI** | `GeminiConfig`, `GeminiServiceImpl`, `ApiGeminiController` | Sync HTTPS (`google-genai` SDK) | Validated user `prompt` (`@NotBlank @Size(max=4000)`) to `models/gemini-2.5-flash` | Concise text answer returned inside `ApiResponse<ChatResponse>` | Conditional bean; skipped cleanly at startup if `GEMINI_API_KEY` is empty |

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

This repository follows **GitHub Flow** and **Conventional Commits**:

1. Branch off `main` using descriptive prefixes (`feat/...`, `fix/...`, `refactor/...`, `docs/...`).
2. Keep changes scoped to a single concern and ensure `./mvnw clean test` passes with 0 warnings.
3. Open a Pull Request into `main`, review, merge, and delete the short-lived branch.

---

## License

Licensed under the [MIT License](LICENSE).
