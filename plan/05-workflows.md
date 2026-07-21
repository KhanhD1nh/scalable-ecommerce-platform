# 05 - Workflows

## User login

1. Client calls `POST /api/v1/auth/login`.
2. Auth Service validates email/password.
3. Auth Service returns access token and refresh token.
4. Client sends access token in `Authorization: Bearer <token>`.
5. Gateway validates JWT before routing protected requests.

## Product browsing

1. Client calls `GET /api/v1/products`.
2. Product Service checks Redis cache for common queries.
3. If cache miss, Product Service reads PostgreSQL or search index.
4. Product Service returns paginated result.

## Add to cart

1. Client calls `POST /api/v1/cart/items`.
2. Gateway validates JWT.
3. Cart Service validates product exists through Product Service.
4. Cart Service stores item in Redis under `cart:{userId}`.
5. Cart Service may store product name/price snapshot for display only.

## Checkout Saga

Recommended implementation for project clarity: orchestration by Order Service with Kafka events.

### Happy path

1. Client calls `POST /api/v1/orders` with `Idempotency-Key`.
2. Order Service reads cart snapshot.
3. Order Service creates order with status `PENDING`.
4. Order Service publishes `OrderCreatedEvent`.
5. Inventory Service consumes `OrderCreatedEvent`.
6. Inventory Service reserves stock atomically:
   - decrease `available_quantity`
   - increase `reserved_quantity`
   - create reservation record
7. Inventory Service publishes `InventoryReservedEvent`.
8. Order Service consumes `InventoryReservedEvent`.
9. Order Service updates order to `PAYMENT_PENDING`.
10. Order Service publishes `PaymentRequestedEvent`.
11. Payment Service consumes `PaymentRequestedEvent`.
12. Payment Service processes mock payment.
13. Payment Service publishes `PaymentSucceededEvent`.
14. Order Service consumes `PaymentSucceededEvent`.
15. Order Service updates order to `PAID`.
16. Order Service publishes `OrderConfirmedEvent`.
17. Inventory Service consumes `OrderConfirmedEvent` and commits reservation:
   - decrease `reserved_quantity`
   - mark reservation `COMMITTED`
18. Notification Service sends order confirmation.
19. Cart Service clears cart after order paid.

### Inventory failure path

1. Inventory Service cannot reserve all items.
2. Inventory Service publishes `InventoryReservationFailedEvent`.
3. Order Service updates order to `CANCELLED` or `FAILED`.
4. Notification Service may send failure notification.
5. Cart remains unchanged so user can modify quantities.

### Payment failure path

1. Payment Service publishes `PaymentFailedEvent`.
2. Order Service updates order to `FAILED`.
3. Order Service publishes `OrderCancelledEvent`.
4. Inventory Service releases reservation:
   - increase `available_quantity`
   - decrease `reserved_quantity`
   - mark reservation `RELEASED`
5. Notification Service sends payment failure notification.

## Idempotency

### Order creation

Order Service must enforce unique `(user_id, idempotency_key)`.

If the same request is retried:

- Return the existing order if request matches.
- Reject with conflict if the same idempotency key is reused for different cart/request data.

### Payment processing

Payment Service must enforce unique `order_id` or `idempotency_key`.

If the same event is consumed twice:

- Do not charge twice.
- Return/publish the same payment result.

### Event consumers

Each critical consumer should store processed `event_id`.

If duplicate event arrives:

- Acknowledge without reapplying side effects.

## Retry and DLQ

Transient errors:

- Retry with exponential backoff.
- Examples: temporary DB issue, provider timeout.

Non-retryable errors:

- Invalid payload.
- Missing required product/order after max retry.
- Schema incompatibility.

After max retry:

- Send event to dead-letter topic.
- Store failure details in logs/metrics.
- Expose operational visibility through dashboard or endpoint.

## Outbox pattern

Use outbox for domain events that must not be lost:

- `OrderCreatedEvent`
- `PaymentSucceededEvent`
- `PaymentFailedEvent`
- `InventoryReservedEvent`
- `InventoryReservationFailedEvent`

Flow:

1. Write domain state and outbox row in the same DB transaction.
2. Background publisher reads pending outbox rows.
3. Publish to Kafka.
4. Mark outbox row as published.

This avoids the common failure where database commit succeeds but Kafka publish fails.

## Standard Event Envelope Format

All Kafka messages published across services wrap domain payloads inside a standardized custom event envelope. This project can later migrate to full CloudEvents, but the schema below is intentionally project-specific and optimized for simple implementation.

```json
{
  "eventId": "123e4567-e89b-12d3-a456-426614174000",
  "eventType": "OrderCreatedEvent",
  "aggregateId": "order-uuid",
  "producer": "order-service",
  "timestamp": "2026-07-21T16:25:00Z",
  "traceId": "trace-id-xyz",
  "payload": {
    "orderId": "order-uuid",
    "userId": "user-uuid",
    "totalAmount": 299.99,
    "currency": "USD",
    "items": [
      { "productId": "prod-uuid", "quantity": 2, "price": 149.99 }
    ]
  }
}
```

Kafka headers should carry tracing metadata separately:

- `traceparent`: W3C trace context.
- `tracestate`: W3C trace state, if present.
- `correlationId`: application-level request correlation id, if used.

If strict CloudEvents compatibility is required later, map the current envelope as follows:

- `eventId` -> `id`
- `eventType` -> `type`
- `producer` -> `source`
- `timestamp` -> `time`
- `payload` -> `data`
