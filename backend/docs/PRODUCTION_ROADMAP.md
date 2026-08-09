# Parda House — Production Roadmap

> **Purpose:** Step-by-step plan to take Parda House from its current state to a production-ready, microservices-aligned e-commerce platform.  
> **Approach:** GitHub first → foundation fixes → complete core features → extract services → add Kafka, Redis, circuit breaker → full testing → deploy.  
> **Rule:** Complete and test each phase before moving to the next.

---

## Table of Contents

1. [Target Architecture](#1-target-architecture)
2. [Repository Strategy (GitHub)](#2-repository-strategy-github)
3. [Phase 0 — GitHub Upload (START HERE)](#phase-0--github-upload-start-here)
4. [Phase 1 — Foundation & Security Baseline](#phase-1--foundation--security-baseline)
5. [Phase 2 — Complete Core API (Monolith)](#phase-2--complete-core-api-monolith)
6. [Phase 3 — Harden common-util-service](#phase-3--harden-common-util-service)
7. [Phase 4 — Redis Integration](#phase-4--redis-integration)
8. [Phase 5 — Kafka Event Bus](#phase-5--kafka-event-bus)
9. [Phase 6 — Payment Microservice](#phase-6--payment-microservice)
10. [Phase 7 — Email Notification Microservice](#phase-7--email-notification-microservice)
11. [Phase 8 — Circuit Breaker & Resilience](#phase-8--circuit-breaker--resilience)
12. [Phase 9 — Frontend Completion](#phase-9--frontend-completion)
13. [Phase 10 — Testing Strategy (All Layers)](#phase-10--testing-strategy-all-layers)
14. [Phase 11 — DevOps & Production Deployment](#phase-11--devops--production-deployment)
15. [Phase 12 — IT Standards & Design Patterns Checklist](#phase-12--it-standards--design-patterns-checklist)
16. [Implementation Order Summary](#implementation-order-summary)
17. [Definition of Done (Production)](#definition-of-done-production)

---

## 1. Target Architecture

### Services (4 Spring Boot apps + 1 shared library + 1 frontend)

| Service | Port (dev) | Responsibility |
|---------|------------|----------------|
| **common-util-service** | N/A (library JAR) | JWT, exceptions, logging, shared DTOs/enums |
| **parda-house** (API / Order service) | 9090 | Users, products, cart, wishlist, orders, auth, OAuth2 |
| **parda-house-payment** | 9091 | Payment initiation, status, refunds (mock → Stripe/Razorpay later) |
| **parda-house-notification** | 9092 | Email notifications (order confirmed, shipped, payment failed) |
| **parda-house-frontend** | 4200 | Angular SPA |

### High-level flow

```mermaid
flowchart TB
  subgraph Client
    FE[Angular Frontend :4200]
  end

  subgraph Core
    API[parda-house API :9090]
    LIB[common-util-service JAR]
  end

  subgraph Async
    K[(Apache Kafka)]
  end

  subgraph Supporting
    PAY[parda-house-payment :9091]
    NOTIF[parda-house-notification :9092]
  end

  subgraph Data
    MYSQL[(MySQL)]
    REDIS[(Redis)]
  end

  FE -->|REST + JWT| API
  API --> LIB
  API --> MYSQL
  API --> REDIS
  API -->|publish events| K
  K -->|order.payment.requested| PAY
  K -->|payment.completed / failed| API
  K -->|notification.requested| NOTIF
  PAY -->|publish payment events| K
  NOTIF -->|SMTP / SendGrid| EMAIL[Email Provider]
  API -.->|optional sync fallback| PAY
  API -.->|Resilience4j circuit breaker| PAY
```

### Kafka topics (planned)

| Topic | Producer | Consumer(s) | Purpose |
|-------|----------|-------------|---------|
| `order.created` | parda-house | payment (optional), notification | New order placed |
| `payment.requested` | parda-house | payment | Trigger payment processing |
| `payment.completed` | payment | parda-house, notification | Update order, send receipt |
| `payment.failed` | payment | parda-house, notification | Mark order failed, alert user |
| `order.status.changed` | parda-house | notification | Shipped, delivered emails |
| `user.registered` | parda-house | notification | Welcome email |

### Design patterns to apply

| Pattern | Where |
|---------|-------|
| **Layered architecture** | All Spring Boot services (controller → service → repository) |
| **DTO / Mapper** | Separate API models from entities; use MapStruct |
| **Repository** | JPA repositories (already in place) |
| **Strategy** | Payment providers (Mock, Stripe, Razorpay) |
| **Event-driven / Pub-Sub** | Kafka between services |
| **Saga (choreography)** | Order → Payment → Notification (no 2PC) |
| **Circuit Breaker** | Resilience4j when API calls payment sync endpoint |
| **Cache-Aside** | Redis for product catalog, user profile |
| **API Gateway** (optional Phase 11+) | Single entry point, rate limiting |
| **Outbox pattern** (Phase 5+) | Reliable event publishing from DB transactions |

---

## 2. Repository Strategy (GitHub)

### Recommended: **4 separate repositories** (microservices best practice)

| GitHub Repo Name | Local Folder | Visibility |
|------------------|--------------|------------|
| `common-util-service` | `common-util-service` | Public or Private |
| `parda-house` | `parda-house` | Public or Private |
| `parda-house-payment` | `parda-house-payment` *(new)* | Public or Private |
| `parda-house-notification` | `parda-house-notification` *(new)* | Public or Private |
| `parda-house-frontend` | `parda-house-frontend` | Public or Private |

**Dependency order:** `common-util-service` → all Spring Boot apps → frontend (no dependency on backend repo).

### Alternative: Monorepo `parda-house-platform`

Use one repo with folders: `/common-util-service`, `/parda-house`, `/payment`, `/notification`, `/frontend`.  
Easier for solo dev; less ideal for independent CI/CD per service. **We proceed with separate repos unless you choose otherwise.**

---

## Phase 0 — GitHub Upload (START HERE)

**Goal:** All existing code on GitHub with zero secrets, clean history, ready for CI.

### 0.1 Pre-upload security cleanup (CRITICAL — do before any push)

- [ ] Remove hardcoded secrets from `parda-house/src/main/resources/application-dev.yml`:
  - DB password
  - Google OAuth `client-secret`
- [ ] Move all secrets to `.env` (gitignored) or GitHub Secrets (for CI)
- [ ] Create `application-dev.yml.example` with placeholder values
- [ ] Add `logs/` to `parda-house/.gitignore`
- [ ] Add `.metadata/`, `*.log` to `parda-house/.gitignore`
- [ ] Remove `jwt.secret` plain text from common-lib; use env var only
- [ ] Add `.env` to `common-util-service/.gitignore`
- [ ] Add `environment.prod.ts` pattern: use build-time env, never commit API keys

### 0.2 Initialize Git — common-util-service

```powershell
cd C:\Users\yash5\Desktop\common-util-service
git init
git add .
git commit -m "Initial commit: shared JWT, exception handling, logging library"
git branch -M main
git remote add origin https://github.com/<YOUR_USERNAME>/common-util-service.git
git push -u origin main
```

### 0.3 Publish common-util-service to GitHub Packages (optional but recommended)

- [ ] Configure `pom.xml` with GitHub Packages repository
- [ ] Or document: consumers run `mvn install` locally until CI publishes the JAR

### 0.4 Initialize Git — parda-house

```powershell
cd C:\Users\yash5\Desktop\parda-house
git init
git add .
git commit -m "Initial commit: Parda House core API"
git branch -M main
git remote add origin https://github.com/<YOUR_USERNAME>/parda-house.git
git push -u origin main
```

### 0.5 Push parda-house-frontend (already has git)

```powershell
cd C:\Users\yash5\Desktop\parda-house-frontend
git add .
git commit -m "Initial commit: Angular 19 storefront"
git remote add origin https://github.com/<YOUR_USERNAME>/parda-house-frontend.git
git push -u origin main
```

### 0.6 Add README to each repo

Each README must include:
- Project description
- Prerequisites (Java 17, Node 20, MySQL, Redis, Kafka)
- How to run locally
- Link to sibling repos
- Environment variables table

### 0.7 Phase 0 — Testing / Done

| Check | Pass criteria |
|-------|---------------|
| No secrets in git history | `git log -p` shows no passwords/tokens |
| All 3 repos on GitHub | Remote URLs accessible |
| Clone + build works | Fresh clone → `mvn install` (lib) → `mvn spring-boot:run` (API) → `ng serve` (FE) |

---

## Phase 1 — Foundation & Security Baseline

**Goal:** Fix known bugs, align JWT contract, standardize config, add health checks.

### 1.1 Fix common-lib bugs

- [ ] Fix `GlobalExceptionHandler.handleGenericException` — use `eg.getMessage()` and status from exception
- [ ] Add `getStatuscode()` getter on `ExceptionGeneric`
- [ ] Fix JWT secret: Base64-encoded key via `${JWT_SECRET}` env var
- [ ] Add `role` claim in JWT (plain `USER` / `ADMIN` / `RETAILER`) for frontend compatibility
- [ ] Import `RedisConfig` + `LoggerConfig` via `@ImportAutoConfiguration` or `@ComponentScan("com.common_lib")`

### 1.2 Fix parda-house bugs

- [ ] Fix `ChatController` — inject `ChatClient` bean, not `Builder`
- [ ] Add `jwt.secret` to `application.yml` via env: `${JWT_SECRET}`
- [ ] Add Spring Boot Actuator: `/actuator/health`, `/actuator/info`
- [ ] Add Flyway or Liquibase for DB migrations (replace `ddl-auto: update` in prod)

### 1.3 Fix frontend bugs

- [ ] Remove duplicate `@Injectable` in `auth.service.ts`
- [ ] Parse JWT `role` claim correctly (handle `roles` string `"ROLE_USER"` → `"USER"`)
- [ ] Add `environment.example.ts`

### 1.4 Coding standards setup

- [ ] Backend: Google Java Format or Spotless in Maven
- [ ] Backend: Checkstyle / PMD (optional)
- [ ] Frontend: ESLint + Prettier
- [ ] Pre-commit hooks (optional): format on commit
- [ ] Branch strategy: `main` (prod), `develop` (integration), feature branches

### 1.5 Phase 1 — Testing / Done

| Test | Type |
|------|------|
| JWT login returns valid token with `role` claim | Integration |
| Role guard routes ADMIN/RETAILER correctly | Frontend unit + e2e |
| Actuator health UP | Integration |
| No secrets in committed YAML | Manual review |

---

## Phase 2 — Complete Core API (Monolith)

**Goal:** Finish all business features in `parda-house` before splitting services.

### 2.1 Product APIs (align with frontend)

| Endpoint | Method | Role | Status |
|----------|--------|------|--------|
| `/product-api/get-allCurtain` | GET | Public | Exists — add pagination |
| `/product-api/search` | GET | Public | **New** — filter by name, color, material, price |
| `/product-api/{id}` | GET | Authenticated | **New** |
| `/product-api/add-curtain` | POST | RETAILER | Exists |
| `/product-api/{id}` | PUT | RETAILER | **New** |
| `/product-api/{id}` | DELETE | RETAILER | **New** |
| `/product-api/my-products` | GET | RETAILER | **New** |

- [ ] Use Spring Data `Pageable` for pagination
- [ ] Add MapStruct mappers: `Curtain` ↔ `CurtainDto`

### 2.2 Cart APIs (move from localStorage to server)

| Endpoint | Method | Role |
|----------|--------|------|
| `/cart-api` | GET | USER |
| `/cart-api/items` | POST | USER |
| `/cart-api/items/{productId}` | PUT / DELETE | USER |
| `/cart-api/clear` | DELETE | USER |

- [ ] Auto-create cart on user registration
- [ ] Update frontend `CartService` to call API

### 2.3 Wishlist APIs

| Endpoint | Method | Role |
|----------|--------|------|
| `/wishlist-api` | GET | USER |
| `/wishlist-api/toggle/{productId}` | POST | USER |
| `/wishlist-api/{productId}` | DELETE | USER |

### 2.4 Order APIs

| Endpoint | Method | Role |
|----------|--------|------|
| `/order-api/checkout` | POST | USER — creates order, publishes Kafka event (Phase 5) |
| `/order-api` | GET | USER — my orders |
| `/order-api/{id}` | GET | USER |
| `/order-api/{id}/status` | PUT | ADMIN / RETAILER |

- [ ] Use `OrderStatus` enum from common-lib
- [ ] Validate stock on checkout
- [ ] Transactional order creation

### 2.5 Admin & Retailer APIs (wire to frontend)

- [ ] Admin dashboard: list/delete users, list retailers
- [ ] Retailer dashboard: CRUD products, view orders for their products

### 2.6 Phase 2 — Testing / Done

| Test | Coverage |
|------|----------|
| Product CRUD | `@WebMvcTest` + `@SpringBootTest` |
| Cart / Wishlist flow | Integration with Testcontainers MySQL |
| Checkout creates order, decrements stock | Integration |
| Frontend product list pagination | Component + API integration test |

---

## Phase 3 — Harden common-util-service

**Goal:** Publish stable library version consumed by all services.

### 3.1 Restructure (optional but recommended)

```
common-util-service/
├── common-security/     # JWT, filters
├── common-exception/    # handlers, ErrorResponse
├── common-kafka/        # shared event DTOs, serializers (Phase 5)
└── common-logging/      # CustomLogger, logback
```

Or keep single module with clear packages (simpler for now).

### 3.2 Shared Kafka event DTOs (prepare for Phase 5)

- [ ] `OrderCreatedEvent`, `PaymentRequestedEvent`, `PaymentCompletedEvent`, etc.
- [ ] JSON schema versioning field: `"eventVersion": "1.0"`

### 3.3 Versioning & publishing

- [ ] Semantic versioning: `0.1.0` → `1.0.0` at production
- [ ] GitHub Actions: `mvn deploy` to GitHub Packages on tag
- [ ] CHANGELOG.md

### 3.4 Phase 3 — Testing / Done

- [ ] Unit tests for `JwtUtils`, `GlobalExceptionHandler`
- [ ] All consuming services build against published version

---

## Phase 4 — Redis Integration

**Goal:** Use Redis for caching, session-less rate limiting, and optional cart cache.

### 4.1 Infrastructure

- [ ] Docker Compose: Redis 7 (`docker-compose.yml` in parda-house)
- [ ] Import `RedisConfig` from common-lib in all services that need Redis

### 4.2 Cache use cases

| Cache key pattern | TTL | Service |
|-------------------|-----|---------|
| `product:{id}` | 10 min | parda-house |
| `products:page:{page}:{size}` | 5 min | parda-house |
| `user:profile:{email}` | 15 min | parda-house |
| `@CacheEvict` on product update/delete | — | parda-house |

- [ ] Enable `@EnableCaching` (already on main app)
- [ ] Add `@Cacheable` on `ProductService.getById`, `getAllCurtains`
- [ ] Add `@CacheEvict` on write operations

### 4.3 Rate limiting (production)

- [ ] Bucket4j + Redis OR Spring Cloud Gateway rate limit
- [ ] Limits: login 5/min, API 100/min per IP

### 4.4 Phase 4 — Testing / Done

| Test | Pass criteria |
|------|---------------|
| Second product fetch hits cache | Log/cache metrics |
| Product update evicts cache | Stale data not returned |
| Redis down → graceful fallback | App still serves (optional `@Cacheable` unless) |

---

## Phase 5 — Kafka Event Bus

**Goal:** Decouple order flow from payment and notifications.

### 5.1 Infrastructure

```yaml
# docker-compose.yml addition
kafka:
  image: confluentinc/cp-kafka:7.5.0
zookeeper:
  image: confluentinc/cp-zookeeper:7.5.0
```

- [ ] Add `spring-kafka` to parda-house, payment, notification
- [ ] Shared event classes in common-lib (`common-kafka` package)

### 5.2 parda-house (producer)

- [ ] On checkout: save order → publish `payment.requested` (Outbox pattern recommended)
- [ ] Consumer: `payment.completed` → update order status to CONFIRMED
- [ ] Consumer: `payment.failed` → update order status, restore stock

### 5.3 Outbox pattern (production-grade)

- [ ] Table `outbox_events` (id, aggregate_type, payload, status, created_at)
- [ ] Scheduled job publishes pending events to Kafka
- [ ] Idempotent consumers (store `processed_event_id`)

### 5.4 Phase 5 — Testing / Done

| Test | Tool |
|------|------|
| Publish/consume round trip | Testcontainers Kafka |
| Duplicate event ignored | Integration |
| Order checkout → event in topic | `@SpringBootTest` |

---

## Phase 6 — Payment Microservice

**Goal:** Standalone `parda-house-payment` — not embedded in main API.

### 6.1 Create project

```
parda-house-payment/
├── pom.xml                    # depends on common-util-service
├── src/main/java/com/house/payment/
│   ├── PaymentApplication.java
│   ├── controller/PaymentController.java
│   ├── service/PaymentService.java
│   ├── strategy/
│   │   ├── PaymentStrategy.java
│   │   ├── MockPaymentStrategy.java      # dev/test
│   │   └── StripePaymentStrategy.java    # prod (later)
│   ├── consumer/PaymentRequestedConsumer.java
│   ├── producer/PaymentEventProducer.java
│   └── entity/PaymentTransaction.java
└── src/main/resources/application.yml     # port 9091
```

### 6.2 Responsibilities

- [ ] Consume `payment.requested` from Kafka
- [ ] Process payment (mock: auto-success after 2s; real: Stripe/Razorpay)
- [ ] Persist `PaymentTransaction` (id, orderId, amount, status, providerRef)
- [ ] Publish `payment.completed` or `payment.failed`
- [ ] REST API (optional sync path):
  - `POST /api/payments` — initiate
  - `GET /api/payments/{orderId}` — status

### 6.3 Database

- [ ] Separate schema `parda_payment` (microservice DB per service)

### 6.4 Phase 6 — Testing / Done

| Test | Pass criteria |
|------|---------------|
| Mock payment success | Event published, DB record CONFIRMED |
| Mock payment failure | `payment.failed` consumed by main API |
| Invalid amount rejected | 400 + no event |

---

## Phase 7 — Email Notification Microservice

**Goal:** Standalone `parda-house-notification` for all emails.

### 7.1 Create project

```
parda-house-notification/
├── pom.xml
├── src/main/java/com/house/notification/
│   ├── NotificationApplication.java
│   ├── consumer/
│   │   ├── PaymentCompletedConsumer.java
│   │   ├── OrderStatusConsumer.java
│   │   └── UserRegisteredConsumer.java
│   ├── service/EmailService.java
│   ├── template/                          # Thymeleaf HTML emails
│   │   ├── order-confirmed.html
│   │   ├── payment-failed.html
│   │   └── welcome.html
│   └── config/MailConfig.java
└── application.yml                          # port 9092
```

### 7.2 Email provider

| Environment | Provider |
|-------------|----------|
| Dev | MailHog (Docker) or Gmail SMTP |
| Prod | SendGrid / AWS SES |

### 7.3 Kafka consumers

- [ ] `payment.completed` → send order receipt
- [ ] `payment.failed` → send payment failure notice
- [ ] `order.status.changed` → send shipping update
- [ ] `user.registered` → send welcome email

### 7.4 Phase 7 — Testing / Done

| Test | Pass criteria |
|------|---------------|
| Consumer receives event → email sent | MailHog captures message |
| Template renders correctly | Unit test with Thymeleaf |
| Invalid email logged, no crash | Error handling |

---

## Phase 8 — Circuit Breaker & Resilience

**Goal:** Main API resilient when payment/notification services are down.

### 8.1 Add Resilience4j

```xml
<dependency>
  <groupId>io.github.resilience4j</groupId>
  <artifactId>resilience4j-spring-boot3</artifactId>
</dependency>
```

### 8.2 Apply to sync payment fallback (if REST call used)

```yaml
resilience4j.circuitbreaker:
  instances:
    paymentService:
      slidingWindowSize: 10
      failureRateThreshold: 50
      waitDurationInOpenState: 30s
```

- [ ] `@CircuitBreaker(name = "paymentService")` on payment client
- [ ] `@Retry` with exponential backoff (max 3)
- [ ] `@TimeLimiter` for timeouts
- [ ] Fallback: return "Payment processing queued" if Kafka path works

### 8.3 Kafka as primary, REST as fallback

- **Primary:** Async via Kafka (no circuit breaker needed for happy path)
- **Fallback:** Sync REST to payment service with circuit breaker for status checks

### 8.4 Phase 8 — Testing / Done

| Test | Pass criteria |
|------|---------------|
| Payment service down → circuit OPEN | Actuator `/actuator/circuitbreakers` |
| Half-open retry succeeds | Integration |
| User gets meaningful error message | API response + frontend toast |

---

## Phase 9 — Frontend Completion

**Goal:** Full UI wired to all backend APIs and role-based flows.

### 9.1 Feature checklist

- [ ] Admin dashboard (users, retailers, orders overview)
- [ ] Retailer dashboard (product CRUD, my orders)
- [ ] Product detail page
- [ ] Server-synced cart & wishlist
- [ ] Checkout flow → order confirmation page
- [ ] Order history page
- [ ] Profile edit page
- [ ] OAuth2 Google login (already started)
- [ ] Global error handler + toast notifications
- [ ] Loading states, empty states

### 9.2 Frontend standards

- [ ] Standalone components (already used)
- [ ] Smart/dumb component split: container vs presentational
- [ ] Services for HTTP; no HTTP calls in components
- [ ] Reactive forms with validation
- [ ] Lazy-loaded routes (already used)

### 9.3 Phase 9 — Testing / Done

| Test | Tool |
|------|------|
| Auth guard / role guard | Jasmine + Karma |
| Product list loads | Component test with HttpClientTestingModule |
| Checkout E2E | Cypress or Playwright |
| Accessibility basics | axe-core (optional) |

---

## Phase 10 — Testing Strategy (All Layers)

### 10.1 Backend test pyramid

| Layer | Tool | Scope |
|-------|------|-------|
| Unit | JUnit 5, Mockito | Services, mappers, utils |
| Web | `@WebMvcTest`, MockMvc | Controllers |
| Integration | `@SpringBootTest`, Testcontainers | MySQL, Kafka, Redis |
| Contract | Spring Cloud Contract (optional) | API ↔ frontend |

### 10.2 Minimum coverage targets

| Module | Target |
|--------|--------|
| common-util-service | 80% |
| parda-house services | 70% |
| payment / notification | 70% |
| frontend services/guards | 60% |

### 10.3 CI pipeline (each repo)

```yaml
# .github/workflows/ci.yml
on: [push, pull_request]
jobs:
  build:
    - checkout
    - setup Java 17 / Node 20
    - mvn verify / npm ci && ng test --watch=false
    - upload test reports
```

### 10.4 Test data

- [ ] `application-test.yml` with Testcontainers
- [ ] Frontend mock interceptors for offline dev

---

## Phase 11 — DevOps & Production Deployment

### 11.1 Containerization

- [ ] Dockerfile per service (multi-stage Maven build)
- [ ] `docker-compose.yml` for full local stack:
  - MySQL, Redis, Kafka, Zookeeper, MailHog
  - parda-house, payment, notification, frontend (nginx)

### 11.2 Environment configuration

| Env | Config source |
|-----|---------------|
| Local | `.env` + docker-compose |
| Staging | GitHub Secrets + env vars |
| Production | AWS/GCP secrets manager, K8s secrets |

### 11.3 Production checklist

- [ ] `ddl-auto: validate` + Flyway migrations
- [ ] HTTPS / TLS termination (nginx or cloud LB)
- [ ] CORS restricted to production domain
- [ ] Structured JSON logging (Logstash format)
- [ ] Metrics: Micrometer + Prometheus
- [ ] Distributed tracing: Micrometer Tracing + Zipkin/Jaeger
- [ ] Centralized logs: ELK or CloudWatch
- [ ] Database backups
- [ ] Kafka retention & dead-letter topics (`*.DLT`)

### 11.4 Deployment options

| Option | Complexity | Good for |
|--------|------------|----------|
| Docker Compose on VPS | Low | Portfolio / small prod |
| AWS ECS / App Runner | Medium | First cloud deploy |
| Kubernetes (EKS/GKE) | High | Scale, enterprise |

---

## Phase 12 — IT Standards & Design Patterns Checklist

### 12.1 Code quality

- [ ] SOLID principles in service layer
- [ ] No business logic in controllers
- [ ] Constructor injection only (`@RequiredArgsConstructor`)
- [ ] Consistent naming: `*Request`, `*Response`, `*Dto`, `*Service`, `*Controller`
- [ ] JavaDoc on public APIs; Swagger annotations on REST endpoints
- [ ] No `System.out.println` — use `CustomLogger`

### 12.2 Security (OWASP-aligned)

- [ ] Input validation (`@Valid` on all request bodies)
- [ ] SQL injection prevented (JPA parameterized queries)
- [ ] XSS: Angular sanitization + CSP headers
- [ ] CSRF: disabled for stateless JWT API (document why)
- [ ] Password hashing: BCrypt (already in place)
- [ ] Rate limiting on auth endpoints
- [ ] Security headers (HSTS, X-Frame-Options) via Spring Security

### 12.3 API standards

- [ ] Consistent error format (`ErrorResponse` from common-lib)
- [ ] HTTP status codes used correctly
- [ ] API versioning: `/api/v1/...` (refactor when stable)
- [ ] Pagination: `{ content, totalElements, page, size }`
- [ ] OpenAPI docs complete for all endpoints

### 12.4 Git & PR workflow

- [ ] Conventional commits: `feat:`, `fix:`, `docs:`, `test:`
- [ ] PR template with checklist
- [ ] Require CI pass before merge
- [ ] CODEOWNERS (optional)

---

## Implementation Order Summary

| Step | Phase | Duration (est.) | Deliverable |
|------|-------|-----------------|-------------|
| **1** | Phase 0 | 1 day | 3 repos on GitHub, secrets removed |
| **2** | Phase 1 | 2–3 days | JWT fixed, actuator, standards setup |
| **3** | Phase 2 | 1–2 weeks | Full core API + frontend wired |
| **4** | Phase 3 | 2–3 days | common-lib v1.0 published |
| **5** | Phase 4 | 2–3 days | Redis caching live |
| **6** | Phase 5 | 1 week | Kafka events, outbox |
| **7** | Phase 6 | 1 week | Payment microservice |
| **8** | Phase 7 | 3–5 days | Notification microservice |
| **9** | Phase 8 | 2–3 days | Circuit breaker |
| **10** | Phase 9 | 1–2 weeks | Complete frontend |
| **11** | Phase 10 | Ongoing | 70%+ test coverage, CI green |
| **12** | Phase 11 | 1 week | Docker, deploy to cloud |
| **13** | Phase 12 | Ongoing | Security audit, docs |

**Total estimate:** 8–12 weeks part-time, or 4–6 weeks full-time.

---

## Definition of Done (Production)

A feature / phase is **production-ready** when:

1. Code merged to `main` with passing CI
2. Unit + integration tests written and passing
3. No hardcoded secrets
4. Swagger/OpenAPI updated
5. README updated with new env vars / setup steps
6. Tested locally with Docker Compose full stack
7. Error paths handled with proper HTTP codes and user messages
8. Logging added for key business events (order created, payment completed)
9. Frontend and backend tested together manually once
10. Reviewed against Phase 12 checklist

---

## Next Action

**We start with Phase 0 only:**

1. Scrub secrets from YAML files
2. Update `.gitignore` files
3. Create `application-dev.yml.example` templates
4. Initialize git + push all 3 repos to your GitHub account
5. Add README files

When you are ready, say **"Start Phase 0"** and we will implement it step by step with you (including verifying nothing sensitive gets pushed).

---

## Appendix A — Local Docker Compose (target state)

```yaml
version: "3.9"
services:
  mysql:
    image: mysql:8.3
    environment:
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD}
      MYSQL_DATABASE: curtain_house
    ports: ["3306:3306"]

  redis:
    image: redis:7-alpine
    ports: ["6379:6379"]

  zookeeper:
    image: confluentinc/cp-zookeeper:7.5.0
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181

  kafka:
    image: confluentinc/cp-kafka:7.5.0
    depends_on: [zookeeper]
    ports: ["9092:9092"]
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092

  mailhog:
    image: mailhog/mailhog
    ports: ["1025:1025", "8025:8025"]
```

## Appendix B — Environment Variables (all services)

| Variable | Service(s) | Description |
|----------|------------|-------------|
| `JWT_SECRET` | All Spring apps | Base64-encoded HMAC key |
| `DB_URL` | parda-house, payment | JDBC URL |
| `DB_USERNAME` / `DB_PASSWORD` | All with DB | Database credentials |
| `REDIS_HOST` / `REDIS_PORT` | parda-house | Redis connection |
| `KAFKA_BOOTSTRAP_SERVERS` | All except frontend | `localhost:9092` |
| `GOOGLE_CLIENT_ID` / `SECRET` | parda-house | OAuth2 |
| `MAIL_HOST` / `MAIL_USERNAME` / `MAIL_PASSWORD` | notification | SMTP |
| `FRONTEND_URL` | parda-house | OAuth redirect |
| `API_URL` | frontend | Backend base URL |

---

*Document version: 1.0 — Created for step-by-step implementation with full testing.*
