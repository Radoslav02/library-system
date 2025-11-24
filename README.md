# Library System Microservices

## Services
- naming-server: Eureka service discovery
- config-server: Centralized externalized configuration
- gateway-service: API gateway and single external entry (JWT auth forwarding)
- user-service: User registration, authentication (JWT issuing). Own database.
- book-service: Book CRUD, availability flag. Own database.
- rental-service: Book rentals, due dates, overdue email notifications. Own database.

## Authentication & Authorization
JWT issued by `user-service` on login contains claims:
- `sub`: username
- `uid`: user id
- `role`: USER | ADMIN

Each service has a JWT filter validating signature & expiration and creating a `UsernamePasswordAuthenticationToken` with authority `ROLE_<role>`.

Role rules (current):
- ADMIN can add books (`POST /books/addBook`).
- USER can rent and return books (`POST /rentals`).

Future improvement: derive userId from JWT claim instead of request body where still passed.

## Rental Workflow
1. Client authenticates -> receives JWT.
2. Rent book: `POST /rentals` with `bookId` & (temporarily) `userId`.
3. Rental service checks book availability via Feign (circuit breaker protected) and marks unavailable.
4. Return book: `POST /rentals/{id}/return` marks rental returned and sets availability true (with circuit breaker + fallback).
5. Overdue processing: daily scheduled job + manual trigger `POST /email/run-overdue` sends reminder emails.

## Resilience
Resilience4j circuit breakers added around user-service and book-service remote calls in `rental-service`:
- Names: `userService`, `bookService` with simple count-based sliding windows.
- Fallbacks throw domain-specific exceptions mapped to HTTP 503.

Properties configured in `rental-service` `application.properties`.

## Error Handling
Uniform JSON error body (timestamp, status, error, message) for common exceptions.
Service unavailable and circuit breaker open -> 503.
Validation errors -> 400 with field details.
Security errors -> 403.

## Building
From project root:
```
mvn clean install
```

## Running (example local ports)
- naming-server: 8761
- config-server: 8888
- gateway-service: 8080 (assumed)
- user-service: 8081 (assumed)
- book-service: 8082 (assumed)
- rental-service: 8083

Start order: naming-server -> config-server -> services -> gateway.

## Key Endpoints (partial)
User:
- POST /auth/register
- POST /auth/login

Book:
- GET /books/getAll
- POST /books/addBook (ADMIN)
- GET /books/{id}
- GET /books/{id}/available
- POST /books/{id}/availability

Rental:
- GET /rentals
- POST /rentals
- POST /rentals/{id}/return
- POST /email/run-overdue (manual overdue processing)

## Next Steps
- Extract userId from JWT in controllers instead of request body.
- Add ownership & role checks on return and rental endpoints.
- Add metrics & tracing (Micrometer + Zipkin/OpenTelemetry).
- Event-driven consistency (publish events for availability changes).
- Centralized gateway auth (consider Spring Authorization Server or Keycloak).
