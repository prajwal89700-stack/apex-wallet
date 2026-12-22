# ApexWallet — Fintech Wallet & Ledger Backend API

A production-style digital wallet backend built with **Java 21**, **Spring Boot 4.1.3**, and **PostgreSQL 16**, featuring atomic transfers, deadlock-free pessimistic locking, idempotent payments, JWT authentication, and Docker Compose deployment.


## Live Demo
- **Live API Base URL:** https://apex-wallet.onrender.com
- **Interactive Swagger UI:** https://apex-wallet.onrender.com/swagger-ui.html
- **Health Check:** https://apex-wallet.onrender.com/health

> **Note:** Hosted on Render's free tier (with Neon PostgreSQL). If the service has been idle for 15 minutes, the first request may take 1–2 minutes to wake up.

## Key Features
- **Atomic Ledger Transfers (`@Transactional`):** Debits sender, credits receiver, and records an immutable transaction ledger entry in a single database transaction.
- **Concurrency & Deadlock Prevention:** Uses pessimistic write locks (`SELECT ... FOR UPDATE`) with ascending wallet ID lock ordering to prevent race conditions and deadlocks.
- **Idempotency Support:** Optional `Idempotency-Key` request header prevents duplicate transfers on network retries.
- **Schema Migrations (Flyway V1–V4):** Version-controlled PostgreSQL schema with `CHECK (balance >= 0)` constraints and `ddl-auto=validate`.
- **Stateless Security:** Spring Security + `BCryptPasswordEncoder` + `HS512` JWT (`jjwt 0.12.6`) protecting all wallet endpoints.
- **Automated Tests:** JUnit 5 + Mockito unit tests covering transfer logic, insufficient funds, and idempotency.
- **Interactive API Docs:** OpenAPI 3 / Swagger UI available at `/swagger-ui.html`.

## Tech Stack
- **Language & Framework:** Java 21, Spring Boot 4.1.3, Spring Data JPA, Spring Security, Bean Validation
- **Database & Migrations:** PostgreSQL 16, Flyway
- **Security:** `jjwt` 0.12.6 (`HS512`), BCrypt
- **Testing & Docs:** JUnit 5, Mockito, `springdoc-openapi-starter-webmvc-ui` 3.2.0
- **DevOps:** Docker, Docker Compose, Maven Wrapper (`mvnw`)

## API Endpoints
| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Public | Health check |
| `POST` | `/auth/register` | Public | Register a new user |
| `POST` | `/auth/login` | Public | Authenticate and receive a JWT |
| `POST` | `/wallets` | JWT | Create a new wallet |
| `GET` | `/wallets` | JWT | List all wallets |
| `GET` | `/wallets/{id}` | JWT | Get wallet by ID |
| `GET` | `/wallets/{id}/transactions` | JWT | List transaction history for a wallet |
| `POST` | `/wallets/transfer` | JWT | Transfer funds (supports `Idempotency-Key` header) |

## Run Locally with Docker
1. Clone the repository and create a `.env` file in the project root:
   ```env
   DB_PASSWORD=your_strong_password
   JWT_SECRET=your_64_plus_character_random_secret