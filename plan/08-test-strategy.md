# 08 - Test Strategy

This document expands the verification plan into an actionable test strategy for unit tests, integration tests, API automation tests and CI execution.

## Test layers

### Unit tests

Purpose:

- Verify business logic in isolation.
- Run fast without Docker or external infrastructure.
- Catch validation, state transition and idempotency bugs early.

Tools:

- JUnit 5.
- Mockito.
- AssertJ.

Command:

```bash
mvn test
```

### Integration tests

Purpose:

- Verify Spring wiring, repositories, migrations, Redis, Kafka and transactional behavior.
- Run against real infrastructure using Testcontainers.

Tools:

- Spring Boot Test.
- Testcontainers PostgreSQL.
- Testcontainers Redis.
- Testcontainers Kafka.
- Flyway.

Command:

```bash
mvn verify
```

Recommended naming:

- Unit tests: `*Test`
- Integration tests: `*IT`

### API automation tests

Purpose:

- Verify black-box API behavior through the API Gateway.
- Validate auth, request/response shape, status codes and full user journeys.

Recommended primary tool:

- REST Assured with JUnit 5.

Alternative/supporting tool:

- Postman collection with Newman for manual sharing and CI smoke checks.

Suggested module:

- `api-tests`

Command:

```bash
mvn -pl api-tests verify
```

## Unit test matrix

### User/Auth Service

- Register user with valid data.
- Reject duplicate email.
- Reject weak password.
- Hash password before persistence.
- Login with valid credentials.
- Reject login with wrong password.
- Generate access token with expected claims.
- Refresh token success.
- Reject expired/revoked refresh token.

### Product Service

- Create product with valid data.
- Reject duplicate SKU.
- Reject negative price.
- Reject missing category.
- Update product fields.
- Soft delete product.
- Build product search/filter query.
- Cache product detail result.
- Evict cache after product update/delete.

### Inventory Service

- Set stock for product.
- Reserve stock when enough available quantity exists.
- Reject reservation when stock is insufficient.
- Release reservation after payment failure.
- Commit reservation after order confirmation.
- Prevent negative stock under concurrent reservation attempts.
- Ignore duplicate reservation event by `eventId` or `orderId`.

### Cart Service

- Add new item to cart.
- Increase quantity for existing item.
- Update quantity.
- Reject zero or negative quantity.
- Remove item.
- Clear cart.
- Calculate cart snapshot.
- Preserve price/name snapshot rules.

### Order Service

- Create order from valid cart snapshot.
- Reject checkout with empty cart.
- Enforce checkout idempotency by `(userId, idempotencyKey)`.
- Reject idempotency key reused with different request/cart hash.
- Transition `PENDING` to `PAYMENT_PENDING` after inventory reserved.
- Transition to `PAID` after payment success.
- Transition to `FAILED` after payment failure.
- Transition to `CANCELLED` after inventory failure.
- Reject invalid order status transition.
- Write outbox event in same transaction as order state change.

### Payment Service

- Create payment request from `PaymentRequestedEvent`.
- Process mock payment success.
- Process mock payment failure.
- Enforce unique payment per `orderId`.
- Ignore duplicate payment event.
- Publish `PaymentSucceededEvent`.
- Publish `PaymentFailedEvent`.

### Notification Service

- Create notification log from order/payment event.
- Mark notification as sent.
- Increment attempt count on failure.
- Ignore duplicate notification event.
- Select expected template for success/failure event.

### Common Module

- Serialize and deserialize standard event envelope.
- Preserve `eventId`, `eventType`, `aggregateId`, `producer`, `timestamp`, `traceId`.
- Validate required event envelope fields.
- Map domain payload to typed event DTO.
- Map standard error response fields.

## Integration test matrix

### Database and migration

Each PostgreSQL-backed service should have integration tests that verify:

- Flyway migrations run successfully from an empty database.
- Hibernate `ddl-auto=validate` passes after migration.
- Required indexes and unique constraints exist through behavior tests.
- Repository save/find/update/delete behavior works.

Services:

- User/Auth Service.
- Product Service.
- Inventory Service.
- Order Service.
- Payment Service.
- Notification Service, if audit logging is enabled.

### Redis integration

Cart Service:

- Save cart to Redis.
- Read cart from Redis.
- Update existing cart.
- Clear cart.
- TTL is applied.

Product Service:

- Cache product detail.
- Evict cache after product update/delete.

API Gateway:

- Redis-backed rate limiter rejects requests after threshold.

### Kafka integration

Producer tests:

- Order Service publishes `OrderCreatedEvent`.
- Order Service publishes `PaymentRequestedEvent`.
- Order Service publishes `OrderConfirmedEvent`.
- Order Service publishes `OrderCancelledEvent`.
- Inventory Service publishes inventory result events.
- Payment Service publishes payment result events.

Consumer tests:

- Inventory Service consumes `OrderCreatedEvent`.
- Order Service consumes inventory result events.
- Payment Service consumes `PaymentRequestedEvent`.
- Order Service consumes payment result events.
- Notification Service consumes order/payment notification events.

Reliability tests:

- Duplicate event is ignored.
- Transient failure is retried.
- Poison event is sent to DLQ after max attempts.
- Outbox publisher marks events as published only after Kafka publish succeeds.

### Gateway integration

- Route `/api/v1/auth/**` to User/Auth Service.
- Route `/api/v1/products/**` to Product Service.
- Route `/api/v1/cart/**` to Cart Service.
- Route `/api/v1/orders/**` to Order Service.
- Route `/api/v1/payments/**` to Payment Service.
- Reject protected routes without JWT.
- Reject protected routes with invalid JWT.
- Allow protected routes with valid JWT.
- Reject admin route for normal user.
- Allow admin route for admin user.

## API automation test matrix

API automation tests should run as black-box tests against a locally running stack through API Gateway.

Base URL:

```text
http://localhost:8080
```

### Auth API tests

`POST /api/v1/auth/register`

- `201 Created` for valid request.
- `400 Bad Request` for invalid email.
- `400 Bad Request` for weak password.
- `409 Conflict` for duplicate email.

`POST /api/v1/auth/login`

- `200 OK` for valid credentials.
- Response contains `accessToken`, `refreshToken`, `expiresIn`.
- `401 Unauthorized` for wrong password.
- `404 Not Found` or `401 Unauthorized` for unknown user, depending on chosen security policy.

`POST /api/v1/auth/refresh`

- `200 OK` for valid refresh token.
- `401 Unauthorized` for expired/revoked token.

### Product API tests

`POST /api/v1/products`

- `201 Created` for admin.
- `401 Unauthorized` without JWT.
- `403 Forbidden` for normal user.
- `400 Bad Request` for invalid price.
- `409 Conflict` for duplicate SKU.

`GET /api/v1/products`

- `200 OK` with pagination fields.
- Supports keyword filter.
- Supports category filter.
- Supports sorting.

`GET /api/v1/products/{productId}`

- `200 OK` for existing product.
- `404 Not Found` for missing product.

`PUT /api/v1/products/{productId}`

- `200 OK` for admin.
- `403 Forbidden` for normal user.
- `404 Not Found` for missing product.

`DELETE /api/v1/products/{productId}`

- `204 No Content` for admin.
- Deleted product no longer appears in normal listing.

### Inventory API tests

`PUT /api/v1/inventory/products/{productId}`

- `200 OK` for admin.
- `403 Forbidden` for normal user.
- `400 Bad Request` for negative quantity.
- `404 Not Found` for unknown product.

`GET /api/v1/inventory/products/{productId}`

- `200 OK` for existing product inventory.
- `404 Not Found` for unknown product inventory.

### Cart API tests

`GET /api/v1/cart`

- `200 OK` returns empty cart for new user.
- `401 Unauthorized` without JWT.

`POST /api/v1/cart/items`

- `200 OK` or `201 Created` adds item.
- `400 Bad Request` for zero/negative quantity.
- `404 Not Found` for missing product.
- Adding same product twice updates quantity according to chosen rule.

`PUT /api/v1/cart/items/{productId}`

- `200 OK` updates quantity.
- `400 Bad Request` for invalid quantity.

`DELETE /api/v1/cart/items/{productId}`

- `204 No Content` removes item.

`DELETE /api/v1/cart`

- `204 No Content` clears cart.

### Order API tests

`POST /api/v1/orders`

- `201 Created` for valid checkout.
- Requires `Idempotency-Key` header.
- `400 Bad Request` for missing `Idempotency-Key`.
- `400 Bad Request` for empty cart.
- Duplicate request with same `Idempotency-Key` returns same order.
- Same `Idempotency-Key` with changed cart/request returns `409 Conflict`.
- Insufficient inventory results in `FAILED` or `CANCELLED` order.

`GET /api/v1/orders/{orderId}`

- `200 OK` for own order.
- `403 Forbidden` for another user's order.
- `404 Not Found` for missing order.

`GET /api/v1/orders`

- `200 OK` returns current user's orders only.
- Supports pagination.

`POST /api/v1/orders/{orderId}/cancel`

- `200 OK` or `202 Accepted` for cancellable order.
- `409 Conflict` for already paid/shipped order if cancellation is not allowed.

### Payment API tests

`GET /api/v1/payments/{paymentId}`

- `200 OK` for existing own payment.
- `403 Forbidden` for another user's payment.
- `404 Not Found` for missing payment.

`POST /api/v1/payments/mock-callback`

- `200 OK` for valid success callback.
- `200 OK` for valid failure callback.
- Duplicate callback is idempotent.
- `400 Bad Request` for invalid result.

## End-to-end API scenarios

### Happy path checkout

1. Register user.
2. Login user.
3. Login admin or use seeded admin token.
4. Create category.
5. Create product.
6. Set inventory quantity.
7. List products.
8. Add product to cart.
9. Checkout with `Idempotency-Key`.
10. Poll order status until `PAID`.
11. Get inventory and verify reservation was committed.
12. Get cart and verify it is empty.
13. Verify notification log or notification mock endpoint.

### Insufficient stock checkout

1. Create product with stock `1`.
2. Add quantity `2` to cart.
3. Checkout.
4. Poll order status until `FAILED` or `CANCELLED`.
5. Verify inventory remains consistent.
6. Verify cart remains available.

### Payment failure checkout

1. Create product with enough stock.
2. Add item to cart.
3. Checkout using payment method configured to fail.
4. Poll order status until `FAILED`.
5. Verify inventory reservation is released.
6. Verify notification failure record exists.

### Duplicate checkout

1. Create product with enough stock.
2. Add item to cart.
3. Send checkout request twice with the same `Idempotency-Key`.
4. Verify only one order exists.
5. Verify both responses reference the same `orderId`.

## Test data strategy

Use deterministic test data:

- Seed admin user at startup in local/test profile.
- Generate unique user email per test run.
- Generate unique SKU per test run.
- Use known product and inventory quantities in E2E scenarios.
- Clear or isolate test data between test classes.

Recommended isolation:

- Unit tests use in-memory objects only.
- Integration tests use Testcontainers and clean database per test class.
- API tests run against a disposable Docker Compose stack or test profile.

## CI strategy

Minimum CI stages:

1. Compile all modules.
2. Run unit tests.
3. Run integration tests with Testcontainers.
4. Build Docker images.
5. Optionally start Docker Compose and run API automation smoke tests.

Suggested commands:

```bash
mvn clean verify
mvn -pl api-tests verify
```

API smoke tests may be separated from normal PR checks if they are slow. At minimum, run them before merging major workflow changes.

## Coverage expectations

Minimum practical targets:

- Domain/service unit tests for critical business rules.
- Integration tests for every PostgreSQL-backed service migration.
- Kafka integration tests for every critical event producer/consumer.
- API automation coverage for all public endpoints in `plan/03-api-contracts.md`.
- E2E API automation for happy path, insufficient stock, payment failure and duplicate checkout.

Avoid chasing arbitrary line coverage if core workflows are not tested. Behavioral coverage is more important for this project.

