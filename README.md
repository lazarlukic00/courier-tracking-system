# Courier Tracking System

![CI](https://github.com/lazarlukic00/courier-tracking-system/actions/workflows/ci.yml/badge.svg)

A courier service platform: a sender creates a shipment, the system assigns it to a courier in the recipient's zone, and the recipient follows the shipment history and the courier's live location on a map using a tracking number.

> 🚧 **Work in progress.** The Shipment Service backend is complete: authentication, shipments, status transitions and public tracking. Next: Angular frontend.

## Tech stack

Java 21 · Spring Boot 3 · Spring Security (JWT) · PostgreSQL · Flyway · Docker · JUnit 5 · Mockito · GitHub Actions · OpenAPI/Swagger

Planned: Apache Kafka · Redis · Angular · Testcontainers

## Progress

| Phase | Scope | Status |
| --- | --- | --- |
| 0 | System design: use case, class, ER, component, sequence and state diagrams | ✅ Done |
| 1 | Shipment Service foundation: PostgreSQL in Docker, Flyway, JWT authentication, error handling, Swagger, unit tests, CI | ✅ Done |
| 2 | Shipments, tracking numbers, status transitions, public tracking, Angular frontend | ⏳ In progress: backend done, frontend next |
| 3 | Kafka, Dispatch Service, courier assignment, Redis, live map | ⬜ Planned |
| 4 | Reliability: Transactional Outbox, idempotent consumers, Testcontainers | ⬜ Planned |
| 5 | Admin features, deployment, demo data | ⬜ Planned |

## Features implemented

- User registration and login with BCrypt password hashing
- Stateless JWT authentication with a custom Spring Security filter
- Consistent JSON error responses (400, 401, 403, 404, 409) with field-level validation errors
- Separate PostgreSQL database and user per service, schema versioned with Flyway
- Interactive API documentation with JWT support (Swagger UI)
- Shipments with generated tracking numbers (`CT-2026-000001`) from a database sequence
- Shipment lifecycle as a state machine inside the entity: invalid transitions are rejected with 409 Conflict
- Append-only shipment history: every status change is recorded with time and description
- Senders see and cancel only their own shipments (ownership checked in the query, others get 404)
- Shipment list filtered by date range in the Belgrade time zone, without N+1 queries
- Public tracking by tracking number that exposes status and history only, no personal data
- Optimistic locking on shipments (`@Version`)
- 30 unit tests (JUnit 5, Mockito, AssertJ) run on every push by GitHub Actions, with a published test report

## API

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | – | Register a new sender account |
| POST | `/api/auth/login` | – | Log in and receive a JWT access token |
| GET | `/api/users/me` | Bearer token | Get the currently logged-in user |
| POST | `/api/shipments` | Sender | Create a shipment |
| GET | `/api/shipments?from=&to=` | Sender | List your shipments, newest first, optional date range |
| GET | `/api/shipments/{id}` | Sender | Get one of your shipments with its full history |
| POST | `/api/shipments/{id}/cancel` | Sender | Cancel a shipment before pickup |
| GET | `/api/track/{trackingNumber}` | – | Public tracking: status and history |

Full interactive documentation: http://localhost:8081/swagger-ui.html

## Running locally

Requirements: Docker Desktop and Java 21.

1. Start the database:
   ```bash
   docker compose up -d
   ```
2. Run the Shipment Service from your IDE (`ShipmentServiceApplication`) or with Maven:
   ```bash
   cd shipment-service
   mvn spring-boot:run
   ```
3. Open the API documentation: http://localhost:8081/swagger-ui.html

Run the tests:
```bash
cd shipment-service
mvn test
```

## Documentation

- [Architecture](docs/architecture.md): component, sequence and state diagrams
- [Use cases](docs/use-cases.md)
- [Class diagram](docs/class-diagram.md)
- [Database](docs/database.md): ER diagram and design decisions
