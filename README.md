# Freight Rating Engine

A production-style Java/Spring Boot backend service for enterprise supply chain freight rating. It evaluates multi-carrier rate rules by route, transport mode, weight slab, and effective date, selects the optimal carrier, caches hot pricing lookups in Redis, and streams quote audit events asynchronously via Apache Kafka.

## Architecture Overview

```text
Client (Postman / Swagger)
        │
        ▼
[ Spring Security 7 — Stateless JWT + RBAC ]
        │
        ▼
[ QuoteService / RateRuleService ]
   ├── Read-through Cache ──► Redis 7 (JSON serialization, 10-min TTL, @CacheEvict on write)
   ├── Persistent Store   ──► PostgreSQL 16 (Flyway V1/V2 schema migrations)
   └── Async Event Stream ──► Apache Kafka (KRaft mode, 3 partitions, lane-keyed)
                                     │
                                     ▼
                           QuoteEventConsumer (audit/analytics consumer group)
```

## Tech Stack

* **Core:** Java 21, Spring Boot 4.2, Spring Data JPA (Hibernate), Maven
* **Security:** Spring Security 7, Stateless JWT Authentication, Role-Based Access Control (`ADMIN` / `USER`), BCrypt
* **Database & Migrations:** PostgreSQL 16, Flyway
* **Caching:** Redis 7 (`@Cacheable`, `@CacheEvict`, Jackson JSON serialization, TTL)
* **Messaging:** Apache Kafka 4.4 (KRaft mode — Zookeeper-free), Spring Kafka (`KafkaTemplate`, `@KafkaListener`)
* **Containerization:** Multi-stage `Dockerfile`, `docker-compose.yml` with service healthchecks & named volumes
* **API Docs & Testing:** OpenAPI / Swagger UI, JUnit 5, Mockito, AssertJ

## Key Engineering Highlights

* **Zero-SELECT Cache Hits:** Caches flat `CachedRateRule` DTOs in Redis (avoiding JPA proxy/lazy-loading serialization issues) and uses `carrierRepository.getReferenceById()` when saving quote history—eliminating database `SELECT` queries on cached rate lookups.
* **Cache Consistency:** Automatically evicts `rateRules` cache entries via `@CacheEvict` whenever new pricing rules are created, with `unless = "#result.isEmpty()"` preventing cache pollution on unmatched routes.
* **Ordered Asynchronous Eventing:** Publishes `QuoteCalculatedEvent` records to a 3-partition `quote-calculated-events` Kafka topic keyed by route (`ORIGIN-DESTINATION`) so events for the same freight lane preserve partition ordering without blocking quote API latency.
* **One-Command Containerized Stack:** Multi-stage Maven + Eclipse Temurin 21 JRE Docker build orchestrated with PostgreSQL, Redis, and Kafka via Docker Compose healthchecks.

## Quick Start (Docker Compose)

**Prerequisites:** Docker Desktop running locally.

```bash
git clone https://github.com/srikanthn029/freight-rating-engine.git
cd freight-rating-engine
docker compose up --build
```

Once all containers pass healthchecks, the API is available at `http://localhost:8081`:
* **Swagger UI:** `http://localhost:8081/swagger-ui/index.html`
* **PostgreSQL (Host Port):** `localhost:5433` (`db: rating_engine`, `user/pass: postgres`)
* **Redis:** `localhost:6379`
* **Kafka Broker:** `localhost:9092`

## Core API Flow

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/login` | Public | Authenticate and receive a JWT Bearer token |
| `POST` | `/api/v1/carriers` | `ADMIN` | Register a new freight carrier |
| `POST` | `/api/v1/rates` | `ADMIN` | Create a carrier rate rule (evicts Redis rate cache) |
| `POST` | `/api/v1/quotes/calculate` | Authenticated | Match active rate slabs, compute fuel surcharge, select cheapest carrier, persist history, and publish Kafka event |
| `GET` | `/api/v1/quotes/history` | Authenticated | Fetch paginated quote calculation history |

## Running Tests

```bash
mvn test
```