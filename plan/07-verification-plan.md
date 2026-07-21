# 07 - Verification Plan

## Automated tests

### Unit tests

Use:

- JUnit 5.
- Mockito.
- AssertJ.

Targets:

- Auth password/token logic.
- Product validation.
- Cart quantity rules.
- Order status transitions.
- Inventory reservation/release logic.
- Payment idempotency.
- Event handler duplicate detection.

### Integration tests

Use:

- Spring Boot Test.
- Testcontainers for PostgreSQL, Redis and Kafka.

Targets:

- Repository mappings.
- Redis cart persistence.
- Kafka producer/consumer flow.
- Order Saga happy path.
- Inventory failure path.
- Payment failure path.

### Contract/API tests

Minimum:

- Validate request/response shape for public APIs.
- Ensure auth-protected endpoints reject unauthenticated requests.
- Ensure role-protected endpoints reject normal users.

## Manual E2E demo flow

### Setup

1. Run `docker compose up --build`.
2. Confirm all service health endpoints are UP.
3. Open logs or monitoring dashboard.

### Flow

1. Register user.
2. Login and copy JWT.
3. Register admin or seed admin.
4. Create category.
5. Create product.
6. Set inventory quantity.
7. List products as user.
8. Add product to cart.
9. Checkout cart.
10. Watch order move through statuses:
    - `PENDING`
    - `PAYMENT_PENDING`
    - `PAID`
11. Confirm inventory reserved quantity is committed.
12. Confirm cart is cleared.
13. Confirm notification log exists.

## Failure scenarios

### Insufficient stock

1. Set product stock to `1`.
2. Add quantity `2` to cart.
3. Checkout.
4. Expected:
   - order is `CANCELLED` or `FAILED`
   - inventory remains unchanged
   - cart remains available for correction

### Payment failed

1. Checkout with payment method configured to fail.
2. Expected:
   - order becomes `FAILED`
   - inventory reservation is released
   - notification log records failure

### Duplicate checkout request

1. Send same checkout request twice with same `Idempotency-Key`.
2. Expected:
   - only one order is created
   - response returns the same order

### Duplicate payment event

1. Publish same `PaymentSucceededEvent` twice.
2. Expected:
   - order remains `PAID`
   - inventory commit happens once
   - notification is not duplicated, or duplicate is safely ignored

### Poison event

1. Publish malformed event to a consumer topic.
2. Expected:
   - consumer retries according to policy
   - event is moved to DLQ after max attempts
   - error is visible in logs/metrics

## Acceptance checklist

- [ ] Project starts with `docker compose up --build`.
- [ ] API Gateway routes to all services.
- [ ] Auth register/login works.
- [ ] JWT validation works.
- [ ] Product CRUD works.
- [ ] Inventory reservation prevents negative stock.
- [ ] Cart APIs work with Redis.
- [ ] Order checkout Saga happy path works.
- [ ] Inventory failure path works.
- [ ] Payment failure path works.
- [ ] Notification consumer works.
- [ ] Idempotency implemented for checkout and payment.
- [ ] Kafka duplicate event handling implemented for critical consumers.
- [ ] DLQ configured.
- [ ] Actuator health endpoints enabled.
- [ ] Structured logs include trace/correlation id.
- [ ] Unit tests cover core domain logic.
- [ ] Integration tests cover at least one full checkout flow.
- [ ] README explains how to run, test and demo.

