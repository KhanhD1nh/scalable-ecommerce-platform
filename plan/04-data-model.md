# 04 - Data Model

## User/Auth Service

### users

- `id`: UUID, primary key.
- `email`: unique, not null.
- `password_hash`: not null.
- `full_name`: not null.
- `status`: `ACTIVE`, `LOCKED`, `DELETED`.
- `created_at`
- `updated_at`

### roles

- `id`: UUID, primary key.
- `name`: `USER`, `ADMIN`.

### user_roles

- `user_id`
- `role_id`

### refresh_tokens

- `id`: UUID.
- `user_id`
- `token_hash`
- `expires_at`
- `revoked_at`

## Product Service

### categories

- `id`: UUID.
- `name`
- `slug`
- `parent_id`: nullable.
- `created_at`
- `updated_at`

### products

- `id`: UUID.
- `sku`: unique.
- `name`
- `description`
- `category_id`
- `price`
- `currency`
- `status`: `ACTIVE`, `INACTIVE`, `DELETED`.
- `created_at`
- `updated_at`

## Inventory Service

### inventory_items

- `product_id`: UUID, primary key.
- `available_quantity`
- `reserved_quantity`
- `version`: optimistic locking.
- `updated_at`

### inventory_reservations

- `id`: UUID.
- `order_id`: unique.
- `status`: `RESERVED`, `RELEASED`, `COMMITTED`, `FAILED`.
- `created_at`
- `updated_at`

### inventory_reservation_items

- `id`: UUID.
- `reservation_id`
- `product_id`
- `quantity`

## Cart Service

Cart is stored in Redis.

Suggested key:

```text
cart:{userId}
```

Suggested value:

```json
{
  "userId": "uuid",
  "items": [
    {
      "productId": "uuid",
      "quantity": 2,
      "priceSnapshot": 129.99,
      "currency": "USD",
      "productNameSnapshot": "Mechanical Keyboard"
    }
  ],
  "updatedAt": "2026-07-21T10:00:00Z"
}
```

TTL:

- 7 to 30 days depending on expected behavior.

## Order Service

### orders

- `id`: UUID.
- `user_id`
- `status`: `PENDING`, `INVENTORY_RESERVED`, `PAYMENT_PENDING`, `PAID`, `CANCELLED`, `FAILED`.
- `total_amount`
- `currency`
- `shipping_address_id`
- `idempotency_key`
- `created_at`
- `updated_at`

Unique constraint:

- `(user_id, idempotency_key)`

### order_items

- `id`: UUID.
- `order_id`
- `product_id`
- `product_name_snapshot`
- `sku_snapshot`
- `unit_price`
- `quantity`
- `line_total`

### order_events_outbox

- `id`: UUID.
- `aggregate_id`: order id.
- `event_type`
- `payload`
- `status`: `PENDING`, `PUBLISHED`, `FAILED`.
- `created_at`
- `published_at`

## Payment Service

### payments

- `id`: UUID.
- `order_id`: unique.
- `status`: `PENDING`, `SUCCEEDED`, `FAILED`, `CANCELLED`.
- `amount`
- `currency`
- `provider`: `MOCK`, `STRIPE`, `VNPAY`.
- `provider_transaction_id`: nullable.
- `idempotency_key`
- `failure_reason`: nullable.
- `created_at`
- `updated_at`

### processed_events

- `event_id`: UUID, primary key.
- `event_type`
- `processed_at`

## Notification Service

### notification_logs

- `id`: UUID.
- `user_id`
- `order_id`: nullable.
- `channel`: `EMAIL`, `SMS`.
- `template`
- `status`: `PENDING`, `SENT`, `FAILED`.
- `attempt_count`
- `last_error`
- `created_at`
- `updated_at`

## Data ownership rules

- User service owns user identity.
- Product service owns product/catalog information.
- Inventory service owns stock.
- Cart service owns temporary user cart.
- Order service owns order lifecycle.
- Payment service owns payment lifecycle.
- Notification service owns notification attempts.

No service should write directly to another service's database.

## Database Migration Strategy (Flyway)

To enforce strict database version control and avoid Hibernate `ddl-auto` synchronization issues across environments:

- Each PostgreSQL-backed microservice manages its own isolated **Flyway Migration** (`org.flywaydb:flyway-core`) against its own database/schema.
- Flyway migrations run automatically on startup before Hibernate schema validation.
- SQL migration scripts are versioned sequentially in `src/main/resources/db/migration/`:
  - `V1__init_schema.sql`: Initial tables, indexes, constraints.
  - `V2__add_outbox_table.sql`: Transactional outbox / idempotency schema additions.
- Hibernate `ddl-auto` is set to `validate` in all environments.
- Strict isolation rule: No service may execute Flyway migrations against or access another service's database.