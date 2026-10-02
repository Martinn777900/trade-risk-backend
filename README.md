# Trade & Risk Management Backend

![CI](https://github.com/Martinn777900/trade-risk-backend/actions/workflows/ci.yml/badge.svg)

A Java/Spring Boot backend that simulates capital-markets trade booking and
risk management: counterparties, instruments, trades, counterparty exposure
limits, and live positions. The domain is inspired by trading platforms such
as Murex MX.3.

**Status:** Complete (6/6 phases)

## Features
- Trade booking with counterparty exposure limits: trades that would breach a limit are rejected before they reach the database
- Market data feed: price updates published to Kafka, latest prices cached in Redis
- Live position revaluation from incoming prices
- Stateless JWT authentication with roles (TRADER / RISK_MANAGER), built on Spring Security
- Automated tests: unit tests (JUnit 5, Mockito) and an integration test using Testcontainers
- CI with GitHub Actions: builds and tests on every push

## Architecture
```mermaid
flowchart LR
  Client --> API[Spring Boot REST API]
  API --> DB[(PostgreSQL)]
  API -- publish prices --> Kafka
  Kafka -- consume --> API
  API <--> Redis[(Redis price cache)]
```

## Tech Stack
Java 17, Spring Boot 3, Spring Web, Spring Data JPA, Spring Security (JWT),
PostgreSQL, Apache Kafka, Redis, Docker Compose, JUnit 5, Mockito,
Testcontainers, GitHub Actions, springdoc-openapi (Swagger UI), Lombok

## API overview
| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login` |
| Instruments | `GET/POST /api/instruments`, `GET /api/instruments/{id}` |
| Counterparties | CRUD on `/api/counterparties` |
| Trades | `GET/POST /api/trades`, `GET /api/trades/{id}` |
| Positions | `GET /api/positions/{counterpartyId}` (exposure and risk limit utilization) |
| Market data | `POST /api/market-data/prices`, `GET /api/market-data/prices/{symbol}` |

All endpoints except `/api/auth/**` require a JWT.

## Prerequisites
- Java 17+
- Maven 3.9+
- Docker + Docker Compose (running)

## Running locally
```bash
# 1. Start PostgreSQL, Kafka and Redis
docker compose up -d

# 2. Build and run the tests
mvn clean verify

# 3. Start the application
java -jar target/trade-risk-backend-0.1.0.jar
```
Swagger UI: http://localhost:8080/swagger-ui/index.html

## Configuration
The JWT signing key is read from the `JWT_SECRET` environment variable. A
development default is used when it is not set, so the project runs out of the
box. For any real deployment, set `JWT_SECRET` to a long random value.

## Trying the API
```bash
# Register (returns a JWT)
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"demo","password":"Test1234!","role":"TRADER"}'

# Use the token on a protected endpoint
curl -H "Authorization: Bearer <token>" http://localhost:8080/api/instruments
```
Calling a protected endpoint without a token returns `403`.

## Tests
3 unit tests and 1 integration test (Testcontainers starts a real database).
Docker must be running for the integration test.

## Design decisions
- **Risk checks before persistence:** a trade that would breach a counterparty's exposure limit is rejected before it is saved, so the database never holds an invalid state.
- **Kafka for the price feed, Redis for the latest prices:** Kafka decouples publishing from consuming, and Redis gives fast reads of the latest price per symbol.
- **Stateless JWT:** no server-side sessions, so the API is easy to scale.