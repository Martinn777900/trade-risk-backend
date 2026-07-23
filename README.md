# Trade & Risk Management Backend

A Java/Spring Boot backend that simulates a simplified capital-markets trade
booking and risk system — the kind of domain used by platforms like Murex's
MX.3 (trade lifecycle, counterparty risk, real-time positions).

**Status: Phase 1 of 6** — project skeleton + one full vertical slice
(Counterparty CRUD) wired end-to-end: Controller → Service → Repository → DB,
with validation, centralized error handling, and unit tests.

## Roadmap

- [x] **Phase 1** — Project setup, Counterparty CRUD
- [ ] **Phase 2** — Trade & Instrument domain, trade booking API
- [ ] **Phase 3** — Position calculation engine + risk limit checks
- [ ] **Phase 4** — Security (Spring Security + JWT, roles: TRADER / RISK_MANAGER)
- [ ] **Phase 5** — Kafka market data feed + Redis price cache, live position revaluation
- [ ] **Phase 6** — Integration tests (Testcontainers), CI pipeline, deployment

## Tech Stack

- Java 17, Spring Boot 3
- Spring Web, Spring Data JPA, Spring Validation
- PostgreSQL (via Docker)
- Lombok
- springdoc-openapi (Swagger UI)
- JUnit 5 + Mockito

## Prerequisites

- Java 17+ (`java -version`)
- Maven 3.9+ (`mvn -version`) — or just use your IDE (IntelliJ has Maven built in)
- Docker + Docker Compose

## Running locally

1. Start the database:
   ```bash
   docker compose up -d
   ```

2. Run the application:
   ```bash
   mvn spring-boot:run
   ```

3. The API is now available at `http://localhost:8080`
   Swagger UI: `http://localhost:8080/swagger-ui.html`

## Running tests

```bash
mvn test
```

## Example requests

Create a counterparty:
```bash
curl -X POST http://localhost:8080/api/counterparties \
  -H "Content-Type: application/json" \
  -d '{"name":"Emirates NBD","countryCode":"AE","riskLimit":1000000.00}'
```

List counterparties:
```bash
curl http://localhost:8080/api/counterparties
```

## Project structure

```
src/main/java/com/tradebank/traderisk/
  entity/        JPA entities (DB tables)
  repository/    Spring Data repositories
  dto/           Request/response objects (never expose entities directly)
  service/       Business logic
  controller/    REST endpoints (thin — delegate to services)
  exception/     Custom exceptions + centralized error handling
```

## Why this project

This project is built to demonstrate the kind of backend engineering used in
capital-markets software (trade booking, counterparty risk, position
management) — directly relevant to fintech employers such as Murex.
