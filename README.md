# QuickRent Management Backend

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MySQL / TiDB](https://img.shields.io/badge/MySQL-8.0%20%7C%20TiDB%20Cloud-blue.svg)](https://www.mysql.com/)
[![Flyway](https://img.shields.io/badge/Flyway-11.7-cc0200.svg)](https://flywaydb.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

RESTful backend & admin portal for **QuickRent** — a P2P item rental, local delivery/transport, deposit settlement, and real-time notification platform built with **Java 21** and **Spring Boot 3.5**.

---

## Core Capabilities

- **Auth & Security:** Stateless JWT (`ACCESS` / `REFRESH`), `ROLE_USER` & `ROLE_ADMIN`, Anti-IDOR checks via `JwtPrincipal`, persistent `refresh_tokens` revocation on `POST /api/logout`, password change, or account block.
- **P2P Rental & Financial Integrity:** Server-side price calculation, slot-overlap check, `@Lock(PESSIMISTIC_WRITE)` double-booking lock, strict state machine (`PENDING → CONFIRMED → READY_FOR_PICKUP → RENTING → RETURNED → COMPLETED`), payment confirmation, and deposit/penalty settlement.
- **Transport & Delivery:** Driver trips (`PATCH` transitions: `confirm`, `start`, `complete`, `cancel`), passenger seat bookings, and package deliveries linked to rental requests.
- **Notifications, Ratings & AI:** In-app notifications + async FCM push (`AFTER_COMMIT`), verified ratings restricted to `COMPLETED` transactions, optional Gemini AI Q&A, and Thymeleaf Admin Dashboard.

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Backend** | Java 21, Spring Boot 3.5.3 (Web, Data JPA, Security, Validation, Thymeleaf, Actuator) |
| **Database** | MySQL 8 / TiDB Cloud Serverless, Flyway (`V1`–`V3`), H2 (offline `test` profile) |
| **Auth & Mapping** | Nimbus JOSE + JWT (`HS256`), MapStruct 1.6.3 (0 warnings), Lombok 1.18.38 |
| **External Services** | Cloudinary (media), Firebase Admin SDK (async FCM), Google GenAI SDK (Gemini) |
| **Docs, CI & Ops** | Springdoc OpenAPI/Swagger, GitHub Actions CI, Docker & Docker Compose |

---

## High-level System Architecture

Strict Layered Architecture (`Controller → Service → Repository → Entity`) with 100% Constructor Injection, `spring.jpa.open-in-view=false`, and `@EntityGraph` fetch plans.

![High-level System Architecture](docs/images/system-architecture.jpg)

---

## Folder Structure & Data Flow

```text
src/main/java/com/bxt/quickrent_management_be/
├── common/         # ApiResponse<T>, NotificationPushEvent, EnumUtils, PaginationUtils, OnCreate
├── configs/        # Security, Async, Flyway, OpenAPI, Cloudinary, Firebase, Gemini
├── controllers/    # client/ (13 REST APIs -> ApiResponse) & server/ (5 Admin SSR views)
├── dto/            # enums/, request/ (@Valid), response/ (DTOs & PageResponse<T>)
├── entities/       # JPA entities (never exposed directly by REST APIs)
├── exception/      # BusinessException, ErrorCode, GlobalExceptionHandler
├── mappers/        # MapStruct DTO <-> Entity mappers
├── repositories/   # Spring Data JPA, @EntityGraph, Specifications, Pessimistic Locks
├── security/       # JwtAuthenticationFilter, JwtUtils (HS256 / SHA-256), JwtPrincipal, SecurityUtils
└── services/       # Service interfaces & impl/ (@Transactional business logic)
```

**Request Lifecycle:** `dto/request (@Valid)` → `controllers/client` + `JwtPrincipal` → `services/impl` (`SecurityUtils` + rules) ↔ `mappers` → `repositories` ↔ `entities` → `dto/response` wrapped in `ApiResponse<T>` (errors handled uniformly by `GlobalExceptionHandler`).

---

## Multi-Actor Data Interaction (Rental Flow)

```mermaid
sequenceDiagram
    actor Renter
    actor Owner
    participant BE as Backend + DB
    participant Cloud as Cloudinary
    participant FCM as Firebase FCM

    Renter->>BE: POST /api/rental-requests (itemId, start/end)
    Note over BE: Calculate totalPrice on server & check slot overlap
    BE-->>Renter: 201 Created (PENDING)
    BE-->>FCM: [Async] Notify Owner

    Owner->>BE: PATCH /api/rental-requests/{id}/confirm
    Note over BE: Lock Item (PESSIMISTIC_WRITE), create Transaction (HELD deposit)
    BE-->>FCM: [Async] Notify Renter (CONFIRMED)

    Owner->>BE: POST /api/rental-transactions/{txId}/images (PICKUP)
    BE->>Cloud: Upload pickup photos & save URLs
    Note over BE: Request -> READY_FOR_PICKUP
    BE-->>FCM: [Async] Notify Renter

    Renter->>BE: PATCH /api/rental-requests/{id}/start (RENTING)
    Renter->>BE: POST /api/rental-transactions/{txId}/images (RETURN)
    BE->>Cloud: Upload return photos & save URLs
    Note over BE: Request -> RETURNED
    BE-->>FCM: [Async] Notify Owner

    Owner->>BE: PATCH /api/rental-transactions/{txId}/confirm-payment (PAID)
    Owner->>BE: PATCH /api/rental-transactions/{txId}/settle-deposit
    Owner->>BE: PATCH /api/rental-requests/{id}/complete (COMPLETED)
    Renter->>BE: POST /api/ratings (verified COMPLETED participant)
```

- **Auth & Session:** `POST /api/login` stores a SHA-256 hash in `refresh_tokens`; `POST /api/refresh-token` verifies active & non-revoked status; `POST /api/logout`, password change, or account block immediately revokes tokens.
- **Transport:** **Driver** creates trips & advances status via `PATCH`; **Passengers** book seats (capacity-checked) and **Senders** attach packages (optionally linked to `rentalRequestId`).

---

## Third-Party Integrations

| Service | Mode | Data Exchanged | Resilience / Toggle |
|---|---|---|---|
| **MySQL 8 / TiDB Cloud** | Sync JDBC (TLS) | Entities, locks, Flyway `V1`–`V3` migrations | H2 in-memory DB used in `test` profile |
| **Cloudinary** | Sync HTTPS | `MultipartFile` → CDN `secure_url` stored in DB | Validated for ownership & state before upload |
| **Firebase (FCM)** | **Async** (`AFTER_COMMIT`) | Notification payload to device tokens (500/batch) | Batch-deletes `UNREGISTERED` tokens; toggled via `APP_FIREBASE_ENABLED` |
| **Google Gemini** | Sync HTTPS | Validated prompt → AI reply (`gemini-2.5-flash`) | Disabled cleanly if `GEMINI_API_KEY` is blank |

---

## Quick Start

### 1. Configure Environment
```bash
cp .env.example .env
# Fill in DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET (min 32 chars), and Cloudinary keys
```
Key optional variables: `SPRING_PROFILES_ACTIVE` (`dev` / `prod`), `APP_CORS_ALLOWED_ORIGINS`, `FLYWAY_ENABLED`, `APP_FIREBASE_ENABLED`, `GEMINI_API_KEY`. Never commit `.env` or `secrets/`.

### 2. Run Locally (Java 21)
```bash
./mvnw spring-boot:run
# Or specify JDK 21 explicitly:
JAVA_HOME=/path/to/jdk-21 ./mvnw spring-boot:run
```

### 3. Run with Docker Compose
```bash
docker compose up -d --build
docker compose logs -f
```

### Spring Profiles
- `dev`: flexible DDL (`update`) & debug logs.
- `prod`: strict `ddl-auto=validate`, `open-in-view=false`, Flyway enabled, stack traces hidden.
- `test`: isolated in-memory H2 (MySQL mode), zero external dependencies.

---

## API Contract & Endpoints

Every REST endpoint returns a unified `ApiResponse<T>` envelope (and `PageResponse<T>` with `page` / `size <= 50` for lists):

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "Operation completed successfully",
  "data": {},
  "timestamp": "2026-12-15T08:00:00Z"
}
```

- **Swagger UI:** `GET /swagger-ui.html` (`GET /v3/api-docs`)
- **Health Check:** `GET /actuator/health`
- **Admin Portal:** `GET /admin/login`
- **Public APIs:** `POST /api/login`, `/api/register`, `/api/refresh-token`, and read-only `GET` for items, item images, item ratings, and categories. All other `/api/**` routes require a Bearer `ACCESS` JWT.

---

## Testing, CI & Workflow

```bash
./mvnw clean test
```

- Runs completely offline via the H2 `test` profile and automatically on every push/PR to `main` via [`.github/workflows/ci.yml`](.github/workflows/ci.yml).
- **Workflow:** GitHub Flow (`feat/...`, `fix/...`, `refactor/...`, `docs/...`) + Conventional Commits.

## License

MIT License — see [LICENSE](LICENSE).
