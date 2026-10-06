# URL Shortener

A Spring Boot backend application that converts long URLs into short, unique URLs and redirects users to the original URL using the generated short code.

The application uses PostgreSQL for persistent storage and JdbcTemplate for database access. It also includes URL expiration, scheduled cleanup, IP-based rate limiting, validation, exception handling, database indexing, Swagger/OpenAPI, and automated testing.

## Features

- Generate 10-character Base62 short codes
- Short-code collision detection
- URL expiration based on configurable validity
- Redirect users using short codes
- Track redirect counts
- Scheduled cleanup of expired URLs
- IP-based rate limiting using Bucket4j (10 requests per minute per IP)
- Request validation using Bean Validation
- Centralized exception handling
- PostgreSQL indexing on `expires_at`
- Swagger/OpenAPI support
- Automated unit, web-layer, and repository integration tests

## Tech Stack

- **Java:** 21
- **Framework:** Spring Boot 4.1.1
- **Database:** PostgreSQL 18.6
- **Database Access:** Spring JdbcTemplate
- **Rate Limiting:** Bucket4j 8.20.0
- **API Documentation:** Swagger/OpenAPI
- **Testing:** JUnit 5, Mockito, AssertJ, MockMvc
- **Build Tool:** Maven

## Architecture

The application follows a layered architecture:

```text
Client
  │
  ▼
Controller
  │
  ▼
Service
  │
  ▼
Repository
  │
  ▼
PostgreSQL
```


## Supporting Components

- **Validation:** Validates incoming URLs before processing.
- **Rate Limiter:** Applies IP-based rate limiting to the URL-generation endpoint.
- **Exception Handler:** Centralizes application and validation error handling.
- **Scheduler:** Periodically removes expired URLs from the database.


## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/url/generateShortCode` | Generate a shortened URL |
| GET | `/url/{shortCode}` | Redirect to the original URL |

## Generate Short URL

### Example Request

```json
{
  "originalUrl": "https://www.google.com",
  "days": 1
}
```

### Example Response

```json
{
  "short_code": "aB31xY9kP2",
  "original_url": "https://www.google.com",
  "expiresAt": "2026-10-07T10:00:00Z",
  "status": "SUCCESS"
}
````

## Database Design

The application uses PostgreSQL with a `urls` table.

| Column | Description |
|--------|-------------|
| `id` | Primary identifier |
| `original_url` | Original long URL |
| `short_code` | Unique generated short code |
| `created_date` | URL creation timestamp |
| `expires_at` | URL expiration timestamp |
| `redirect_count` | Number of redirects |

A unique constraint is applied to `short_code`, and an index is created on `expires_at` to support expiration-related operations.


## Automated Testing

Automated tests cover the core application layers:

| Layer | Testing Approach |
|-------|------------------|
| Validation | JUnit 5 unit tests |
| Service | JUnit 5 + Mockito + AssertJ |
| Controller | `@WebMvcTest` + MockMvc |
| Repository | `@SpringBootTest` + PostgreSQL integration tests |

Repository tests cover URL persistence, short-code lookup, redirect-count updates, and expired URL cleanup.


## Getting Started

### Prerequisites

- Java 21
- PostgreSQL
- Maven Wrapper

### Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE url_shortener;
```
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/url_shortener
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}
```


```Set the `DB_PASSWORD` environment variable with your PostgreSQL password.```

### Run The Application
```powershell
.\mvnw.cmd spring-boot:run
```


### Run The Tests
```powershell
.\mvnw.cmd test
```


## API Documentation

The application provides Swagger/OpenAPI documentation for exploring and testing the REST APIs.

Swagger UI is available at:

`http://localhost:8080/swagger-ui/index.html`