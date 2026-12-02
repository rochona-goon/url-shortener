# URL Shortener

A Spring Boot backend that converts long URLs into short codes and redirects users to the original URL. It uses PostgreSQL for storage and Spring `JdbcTemplate` for data access, and includes URL expiration with scheduled cleanup, IP-based rate limiting, request validation, centralized error handling, and automated tests.

**Stack:** Java 21 · Spring Boot 4.1.1 · PostgreSQL · JdbcTemplate · Bucket4j · Swagger/OpenAPI · JUnit 5, Mockito, AssertJ, MockMvc

## Features

- 10-character Base62 short codes with collision detection; a database unique constraint is the final safeguard
- Redirects with HTTP 302, with a per-URL redirect counter
- Configurable URL validity in days; expiry is enforced at request time, so an expired link never works even before cleanup runs
- Scheduled cleanup of expired URLs (every 10 minutes)
- IP-based rate limiting on URL creation: 10 requests per minute per IP, HTTP 429 when exceeded
- Bean Validation with a custom `@ValidUrl` constraint (http/https scheme and host required)
- Centralized exception handling with meaningful status codes
- PostgreSQL index on `expires_at`
- Swagger UI for exploring and testing the API
- Unit, web-layer and repository integration tests

## Architecture

```
Client ─► [RateLimitInterceptor] ─► Controller ─► Service ─► Repository ─► PostgreSQL
                (POST only)              │                        ▲
                                  GlobalExceptionHandler          │
                                                          Scheduler (expired-URL cleanup)
```

| Layer | Responsibility |
|---|---|
| Controller | Exposes the REST endpoints and maps HTTP requests to service calls |
| Service | Short-code generation, collision handling, redirect and expiry logic |
| Repository | PostgreSQL access through `JdbcTemplate` |
| Model / DTO | Persisted URL data and request/response objects |
| Validation | Custom `@ValidUrl` constraint for incoming URLs |
| Rate limiting | Interceptor applying a per-IP Bucket4j limit to the creation endpoint |
| Exception handling | Maps application and validation failures to HTTP responses |
| Scheduler | Periodically deletes expired URLs |

## API

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/url/generateShortCode` | Create a short URL |
| `GET` | `/url/{shortCode}` | Redirect to the original URL |

### Create a short URL

```http
POST /url/generateShortCode
Content-Type: application/json

{
  "originalUrl": "https://www.google.com",
  "days": 1
}
```

Response `200 OK`:

```json
{
  "short_code": "aB31xY9kP2",
  "original_url": "https://www.google.com",
  "expiresAt": "2026-10-13T10:00:00Z",
  "status": "SUCCESS"
}
```

### Redirect

```http
GET /url/aB31xY9kP2
```

Returns `302 Found` with the original URL in the `Location` header.

### Status codes

| Status | When |
|---|---|
| `200 OK` | Short URL created |
| `302 Found` | Redirect to the original URL |
| `400 Bad Request` | Missing or invalid URL, or `days` below 1 |
| `404 Not Found` | Short code does not exist |
| `410 Gone` | Short code exists but has expired |
| `429 Too Many Requests` | Rate limit exceeded on URL creation |
| `500 Internal Server Error` | Unexpected error (details are logged, not returned) |

## Design notes

**Short codes.** Each code is 10 random characters from `0-9a-zA-Z`, giving 62¹⁰ ≈ 8.4 × 10¹⁷ possible values, so collisions are rare. They are still handled in two layers: the service checks whether a generated code already exists and regenerates if so, and the `UNIQUE` constraint on `short_code` catches the race where two requests generate the same code at the same moment (the service then retries with a new code).

**Expiry and cleanup.** Expiry is checked on every redirect, which guarantees correctness. The scheduled job only reclaims space by running:

```sql
DELETE FROM urls WHERE expires_at <= CURRENT_TIMESTAMP;
```

**Rate limiting.** A Bucket4j token bucket per client IP (capacity 10, refilled at 10 tokens per minute) guards the creation endpoint through a Spring MVC interceptor. Redirects are not rate limited.

## Database

Create an empty PostgreSQL database:

```sql
CREATE DATABASE url_shortener;
```

On startup, the app runs `src/main/resources/schema.sql`, which creates the
`urls` table and the index on `expires_at` if they don't already exist.

The script does not update existing tables. Schema changes need an explicit
migration, such as an `ALTER TABLE` statement.

### Configuration

| Variable      | Required | Default                                          |
|---------------|----------|--------------------------------------------------|
| `DB_PASSWORD` | Yes      | none                                             |
| `DB_URL`      | No       | `jdbc:postgresql://localhost:5432/url_shortener` |
| `DB_USERNAME` | No       | `postgres`                                       |
| `PORT`        | No       | `8080`                                           |

The index on `expires_at` supports the expired-URL cleanup query.

## Getting started

### Prerequisites

- Java 21
- PostgreSQL (running locally on port 5432)

### Run

1. Create the database:

   ```sql
   CREATE DATABASE url_shortener;
   ```

2. Set your PostgreSQL password. The app reads it from `DB_PASSWORD` and never from source control:

   ```bash
   export DB_PASSWORD=your_password        # macOS / Linux
   $env:DB_PASSWORD = "your_password"      # Windows PowerShell
   ```

3. Start the application (the `urls` table and index are created on first start):

   ```bash
   ./mvnw spring-boot:run          # macOS / Linux
   .\mvnw.cmd spring-boot:run      # Windows
   ```

If your database is not `postgres@localhost:5432/url_shortener`, change the datasource URL and username in `src/main/resources/application.properties`.


### Run with Docker

Requires Docker Desktop. Java and PostgreSQL don't need to be installed.

```bash
export DB_PASSWORD=your_password        # macOS / Linux
$env:DB_PASSWORD = "your_password"      # Windows PowerShell

docker compose up --build
```

Compose starts the app and its own PostgreSQL database. Stop it with
`docker compose down`. Adding `-v` also deletes the database data.

### API documentation

With the app running, open Swagger UI at <http://localhost:8080/swagger-ui/index.html>.

## Testing

```bash
./mvnw test                                  # all tests
./mvnw -Dtest=UrlRepositoryTest test         # repository tests only
```

| Layer | Approach | Covers |
|---|---|---|
| Validation | JUnit 5 | Valid and invalid URL inputs |
| Service | JUnit 5 + Mockito + AssertJ | Code generation, redirects, expiry, collision retry |
| Controller | `@WebMvcTest` + MockMvc + Mockito | Status codes, validation, redirects, exceptions, rate limiting |
| Repository | `@SpringBootTest` + real PostgreSQL | Save, lookup, redirect-count update, expired-URL deletion |

Repository tests run against your local PostgreSQL (the same `url_shortener` database and `DB_PASSWORD`) and roll back after each test, so they leave no data behind. Testcontainers is not used yet.

## Limitations and future work

- **Rate limiting is in-memory and per instance.** Limits are not shared across multiple application instances, and the per-IP bucket map is never evicted. A distributed limiter (for example Redis-backed Bucket4j) would be needed for a multi-instance deployment.
- **Redirect counting writes to the database on every redirect**, which would become a hot spot under heavy traffic. Batching or an in-memory counter flushed periodically would reduce that load.
- **Repository tests depend on a local PostgreSQL.** Testcontainers or a dedicated test database would make them self-contained.
- **Not deployed yet, and no CI or monitoring.**