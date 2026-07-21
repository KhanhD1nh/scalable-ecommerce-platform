# 02 - Architecture

## High-level architecture

Client gọi hệ thống qua API Gateway. Gateway chịu trách nhiệm routing, CORS, JWT validation, rate limiting và request correlation. Các service phía sau sở hữu dữ liệu riêng và giao tiếp qua REST hoặc Kafka event.

```text
Client
  |
  v
API Gateway
  |
  +--> User/Auth Service ---- PostgreSQL
  +--> Product Service ------ PostgreSQL + Redis + Search Index
  +--> Cart Service --------- Redis
  +--> Order Service -------- PostgreSQL ---- Kafka
  +--> Inventory Service ---- PostgreSQL ---- Kafka
  +--> Payment Service ------ PostgreSQL ---- Kafka
  +--> Notification Service - PostgreSQL ---- Kafka
```

## Service boundaries

### API Gateway

Responsibilities:

- Central entry point.
- Route requests to internal services.
- Validate JWT.
- Apply Redis-backed rate limiting.
- Add correlation id/trace id.
- Handle CORS.

Suggested technology:

- Spring Cloud Gateway.
- Spring Security resource server.
- Redis RateLimiter.

### Service Registry

Responsibilities:

- Service registration/discovery trong môi trường local/dev.
- Client-side load balancing.

Suggested technology:

- Eureka for local learning/project demonstration.
- Kubernetes service discovery can replace Eureka in production phase.

### User/Auth Service

Responsibilities:

- Register/login.
- Password hashing.
- JWT/refresh token issuing.
- RBAC roles.
- User profile basic data.

Database:

- PostgreSQL.

### Product Service

Responsibilities:

- Product/category CRUD.
- Product query and filtering.
- Product cache.
- Publish product changes to search index pipeline.

Database:

- PostgreSQL as source of truth.
- Redis for cache.
- Elasticsearch/OpenSearch for search phase.

### Cart Service

Responsibilities:

- Add/remove/update cart items.
- Calculate cart snapshot before checkout.
- Store temporary cart state.

Database:

- Redis.

### Order Service

Responsibilities:

- Create order from cart snapshot.
- Own order lifecycle.
- Orchestrate or react to Saga events.
- Expose order history/status APIs.

Database:

- PostgreSQL.

### Inventory Service

Responsibilities:

- Own stock quantity.
- Reserve stock for order.
- Release stock when payment/order fails.
- Commit reserved stock when order is paid.
- Prevent overselling under concurrent checkout.

Database:

- PostgreSQL.

Note: Nếu muốn giảm scope MVP, Inventory có thể nằm trong Product Service. Tuy nhiên plan này tách Inventory Service để flow Saga rõ ràng và dễ chứng minh khả năng mở rộng.

### Payment Service

Responsibilities:

- Process mock payment.
- Store payment records.
- Enforce idempotency key.
- Publish payment success/failure events.

Database:

- PostgreSQL.

### Notification Service

Responsibilities:

- Listen to business events.
- Send email/SMS mock or real provider.
- Store notification attempts.

Database:

- PostgreSQL optional for notification audit log.

## Communication

Synchronous REST:

- Client to Gateway.
- Gateway to backend services.
- Service-to-service queries only where immediate response is required.

Asynchronous events:

- Order lifecycle.
- Inventory reservation.
- Payment result.
- Notification dispatch.

## Core events

- `OrderCreatedEvent`
- `InventoryReservedEvent`
- `InventoryReservationFailedEvent`
- `PaymentRequestedEvent`
- `PaymentSucceededEvent`
- `PaymentFailedEvent`
- `OrderConfirmedEvent`
- `OrderCancelledEvent`
- `NotificationRequestedEvent`

## Performance & Concurrency Optimization

- **Java 21 Virtual Threads (Project Loom)**: Enable `spring.threads.virtual.enabled=true` for servlet-based Spring MVC services that use blocking I/O such as JDBC, Redis clients, HTTP clients, or mail clients. Virtual threads reduce thread-per-request overhead for blocking workloads; they are not a replacement for reactive non-blocking I/O and should not be treated as a throughput guarantee for CPU-bound work.
- **Gateway threading model**: Spring Cloud Gateway runs on the reactive WebFlux/Netty stack. Keep the gateway non-blocking and avoid blocking calls in filters. Do not rely on virtual threads as the primary concurrency model for the gateway.

## Reliability & Observability Patterns

- Idempotency key for order/payment commands.
- Kafka consumer idempotency table.
- Retry with backoff for transient errors.
- Dead-letter topic for poison messages.
- Outbox pattern for critical domain events from Order/Payment/Inventory.
- Circuit breaker for synchronous calls (Resilience4j).
- Request timeout and fallback for non-critical dependencies.
- **Distributed Tracing Header Propagation**: Micrometer Tracing/OpenTelemetry propagates W3C Trace Context headers (`traceparent`, `tracestate`) across HTTP calls and Kafka message headers. Custom headers such as `kafka_traceId` may be added for application debugging, but they must not replace standard trace propagation.

