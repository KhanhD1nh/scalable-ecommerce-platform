# 06 - Implementation Roadmap

## Phase 0 - Repository setup

Deliverables:

- Maven multi-module project (Java 21, Spring Boot 3.x, Group ID: `com.khanhd1nh`).
- Shared parent `pom.xml` configured for Java 21, dependency management and build plugins.
- Runtime configuration template enables Virtual Threads (`spring.threads.virtual.enabled=true`) only for servlet-based Spring MVC services that use blocking I/O. Do not apply this as the gateway concurrency model.
- Flyway Migration dependencies & standard Event Envelope models in `common`.
- Modules:
  - `api-gateway`
  - `service-registry`
  - `common`
  - `user-service`
  - `product-service`
  - `inventory-service`
  - `cart-service`
  - `order-service`
  - `payment-service`
  - `notification-service`
  - `api-tests` for REST Assured black-box API automation
- `.env.example`
- root `README.md`
- root `docker-compose.yml`

## Phase 1 - Local infrastructure

Deliverables:

- PostgreSQL (Multiple database schemas per service with Flyway).
- Redis.
- Kafka.
- Kafka UI optional.
- Elasticsearch/OpenSearch optional after MVP.
- Prometheus/Grafana optional after MVP.

Verification:

- `docker compose up` starts infrastructure.
- Services can connect to database and Kafka.

## Phase 2 - Gateway, registry and auth

Deliverables:

- Eureka server.
- Spring Cloud Gateway routes.
- JWT auth service.
- Gateway JWT validation.
- SpringDoc OpenAPI (Swagger UI) aggregated at Gateway (`/swagger-ui.html`).
- Basic RBAC.

Verification:

- Register/login works.
- Protected route rejects missing/invalid token.
- Protected route accepts valid token.

## Phase 3 - Product and inventory

Deliverables:

- Category CRUD.
- Product CRUD.
- Product list/detail APIs.
- Inventory set/get APIs.
- Stock reservation API or event consumer.
- Redis cache for product detail/list hot paths.

Verification:

- Admin can create product and stock.
- User can list products.
- Concurrent reservation cannot create negative stock.

## Phase 4 - Cart

Deliverables:

- Redis-backed cart.
- Add/update/remove/clear APIs.
- Product validation.
- Cart snapshot support for checkout.

Verification:

- User can build cart.
- Cart data survives service restart while Redis persists.
- Cart TTL works.

## Phase 5 - Order Saga MVP

Deliverables:

- Create order from cart.
- Order status lifecycle.
- Kafka events:
  - `OrderCreatedEvent`
  - `InventoryReservedEvent`
  - `InventoryReservationFailedEvent`
- Order read APIs.

Verification:

- Checkout creates pending order.
- Successful inventory reservation moves order forward.
- Failed reservation cancels order.

## Phase 6 - Payment and notification

Deliverables:

- Mock payment processing.
- Payment idempotency.
- Payment success/failure events.
- Notification consumer.
- Email mock/log notification.

Verification:

- Payment success makes order `PAID`.
- Payment failure releases inventory and marks order `FAILED`.
- Notification log is created.

## Phase 7 - Reliability and observability

Deliverables:

- Consumer idempotency.
- Retry and DLQ.
- Outbox for critical events.
- Actuator health endpoints.
- Structured JSON logging.
- Trace/correlation id.
- Metrics endpoint.
- Full Observability & Monitoring specification in [09-observability-and-monitoring.md](./09-observability-and-monitoring.md) (Prometheus + Grafana + Zipkin/Tempo + Actuator).

Verification:

- Duplicate event does not duplicate side effects.
- Poison event goes to DLQ.
- Trace id appears across gateway/order/payment logs.

## Phase 8 - CI/CD and polish

Deliverables:

- GitHub Actions or GitLab CI.
- Build all modules.
- Run tests.
- Optionally build Docker images.
- Postman/Insomnia collection.
- Final project README.

Verification:

- CI passes on clean checkout.
- New developer can run project from README only.

## Optional advanced phase

- Elasticsearch/OpenSearch full-text search.
- Kubernetes manifests or Helm chart.
- Real Stripe/VNPay sandbox.
- Frontend app.
- Admin dashboard.
- Product image storage with S3-compatible object storage.
