# QuickRent Management Backend

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MySQL / TiDB](https://img.shields.io/badge/MySQL-8.0%20%7C%20TiDB%20Cloud-blue.svg)](https://www.mysql.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Enterprise-grade RESTful backend & admin management portal for **QuickRent** — a peer-to-peer item rental, local delivery/transport coordination, transaction tracking, and AI-assisted customer support platform.

---

## Table of Contents

- [Key Features](#key-features)
- [Tech Stack](#tech-stack)
- [Architecture & Project Structure](#architecture--project-structure)
- [Prerequisites](#prerequisites)
- [Environment Configuration](#environment-configuration)
- [Getting Started](#getting-started)
  - [Run Locally](#run-locally)
  - [Run with Docker](#run-with-docker)
- [API Documentation & Observability](#api-documentation--observability)
- [Security Overview](#security-overview)
- [Testing](#testing)
- [Branching & Contribution Workflow](#branching--contribution-workflow)
- [License](#license)

---

## Key Features

- **Authentication & RBAC:** Stateless JWT authentication (Access & Refresh tokens with token-type validation) using `nimbus-jose-jwt`, BCrypt password hashing, and role-based access control (`ROLE_USER`, `ROLE_ADMIN`) for REST APIs plus form-based session auth for the `/admin/**` portal.
- **Item & Category Management:** Full CRUD, dynamic multi-criteria search & geolocation filtering via JPA `Specification`, and multi-image upload backed by **Cloudinary**.
- **Rental Lifecycle & Transactions:** End-to-end rental request workflow (`PENDING` → `CONFIRMED` → `RENTING` → `RETURNED` → `COMPLETED` / `CANCELLED` / `REJECTED`), automatic conflict rejection, unique transaction codes (`TX-...`), and pickup/payment confirmation.
- **Transport & Delivery Services:** Driver transport listings, package delivery requests, and passenger ride coordination.
- **Real-Time Notifications:** Persistent in-app notifications paired with optional **Firebase Cloud Messaging (FCM)** multi-device push delivery.
- **Ratings & Reviews:** User/service ratings with database-aggregated average score calculation.
- **AI Assistant:** Optional **Google Gemini** integration (`models/gemini-2.5-flash`) for concise in-app Q&A.
- **Admin Dashboard:** Server-side rendered **Thymeleaf** portal (`/admin/dashboard`) with analytics charts and management views for users, items, categories, rental requests, and transport services.

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Language & Runtime** | Java 21 (LTS) |
| **Framework** | Spring Boot 3.5.3 (Web, Data JPA, Security, Validation, Thymeleaf, Actuator) |
| **Database** | MySQL 8.0 / TiDB Cloud Serverless (HikariCP + Hibernate ORM 6.6) |
| **Authentication** | Nimbus JOSE + JWT (`HS256`), Spring Security 6 |
| **Object Mapping** | MapStruct 1.6.3 + Lombok 1.18.38 |
| **Media Storage** | Cloudinary SDK (`cloudinary-http44`) |
| **Push Notifications** | Firebase Admin SDK 9.6.0 (optional toggle) |
| **Generative AI** | Google GenAI SDK 1.16.0 (optional toggle) |
| **API Docs** | Springdoc OpenAPI / Swagger UI (`2.8.8`) |
| **Build & Container** | Maven Wrapper (`./mvnw`), Multi-stage Docker (`eclipse-temurin:21`) |

---

## Architecture & Project Structure

The codebase follows a layered architecture (`Controller` → `Service` → `Repository` → `Entity`) with DTOs and MapStruct mappers isolating persistence models from API contracts.

```text
src/main/java/com/bxt/quickrent_management_be/
├── configs/            # Security, OpenAPI, Cloudinary, Firebase (optional), Gemini (optional), Constants
├── controllers/
│   ├── client/         # Stateless REST APIs (/api/**)
│   └── server/         # Admin SSR Thymeleaf controllers (/admin/**)
├── dto/
│   ├── enums/          # Domain enums (Role, RentalStatus, PaymentStatus, TransportStatus, ...)
│   ├── request/        # Validated inbound request payloads
│   └── response/       # Outbound response DTOs
├── entities/           # JPA entities & relational mappings
├── exception/          # BusinessException, ErrorCode catalog, GlobalExceptionHandler
├── mappers/            # MapStruct mappers
├── repositories/       # Spring Data JPA repositories & Specifications
├── security/           # JwtUtils, JwtAuthenticationFilter, JwtPrincipal
└── services/           # Business service interfaces & implementations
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
| `DB_URL` | Yes | — | JDBC URL (e.g. `jdbc:mysql://localhost:3306/quickrent_management` or TiDB Cloud SSL URL) |
| `DB_USERNAME` | Yes | — | Database username |
| `DB_PASSWORD` | Yes | — | Database password |
| `JWT_SECRET` | Yes | — | HMAC-SHA256 signing secret (**minimum 32 characters**) |
| `CLOUDINARY_CLOUD_NAME` | Yes | — | Cloudinary cloud name |
| `CLOUDINARY_API_KEY` | Yes | — | Cloudinary API key |
| `CLOUDINARY_API_SECRET` | Yes | — | Cloudinary API secret |
| `GEMINI_API_KEY` | No | `""` | Google Gemini API key (leave empty to disable AI client at startup) |
| `GEMINI_MODEL` | No | `models/gemini-2.5-flash` | Gemini model identifier |
| `APP_FIREBASE_ENABLED` | No | `false` | Set `true` to enable Firebase Admin SDK |
| `APP_FIREBASE_CREDENTIALS_PATH` | No | `""` | Path to Firebase service account JSON (e.g. `secrets/firebase-sa.json`) |
| `JPA_SHOW_SQL` | No | `false` | Enable SQL logging (`true`/`false`) |
| `JPA_DDL_AUTO` | No | `update` | Hibernate DDL strategy (`validate`, `update`, etc.) |

---

## Getting Started

### Run Locally

```bash
# Ensure Java 21 is active
java -version

# Run the application
./mvnw spring-boot:run
```

If your system default JDK is newer/older than 21, specify `JAVA_HOME` explicitly:

```bash
JAVA_HOME=/path/to/jdk-21 ./mvnw spring-boot:run
```

The server starts on `http://localhost:8080`.

### Run with Docker

```bash
# Build the image
docker build -t quickrent-management-be:latest .

# Run the container with your .env file
docker run -d \
  --name quickrent-be \
  -p 8080:8080 \
  --env-file .env \
  quickrent-management-be:latest
```

*(If `APP_FIREBASE_ENABLED=true`, mount your `secrets/` folder with `-v $(pwd)/secrets:/app/secrets:ro`.)*

---

## API Documentation & Observability

| Endpoint | Purpose |
|---|---|
| `GET /swagger-ui.html` | Interactive Swagger UI (supports Bearer JWT authorization) |
| `GET /v3/api-docs` | OpenAPI 3.0 JSON specification |
| `GET /actuator/health` | Application & database health check |
| `GET /admin/login` | Admin portal login page |

---

## Security Overview

- **Public REST Endpoints:** `POST /api/login`, `POST /api/register`, `POST /api/refresh-token`, and read-only `GET` endpoints for public items, item images, categories, and user locations.
- **Protected REST Endpoints:** All other `/api/**` routes require a valid `ACCESS` JWT in `Authorization: Bearer <token>`.
- **Role & Ownership Enforcement:**
  - Public registration always enforces `ROLE_USER` (prevents privilege escalation).
  - Administrative routes (e.g., category mutations) are guarded with `@PreAuthorize("hasRole('ADMIN')")`.
  - Resource mutations (profile, password change, item edit/delete, rental status transitions, FCM token registration) verify ownership against `@AuthenticationPrincipal JwtPrincipal`.
- **Error Handling:** `GlobalExceptionHandler` logs unexpected exceptions internally via SLF4J and returns sanitized JSON error responses without exposing stack traces.

---

## Testing

```bash
./mvnw clean test
```

---

## Branching & Contribution Workflow

This repository follows **GitHub Flow**:

1. Branch off `main` using descriptive prefixes (`feat/...`, `fix/...`, `refactor/...`, `docs/...`).
2. Keep changes scoped to a single concern and ensure `./mvnw clean test` passes.
3. Open a Pull Request into `main`, review, merge, and delete the short-lived branch.

---

## License

Licensed under the [MIT License](LICENSE).
