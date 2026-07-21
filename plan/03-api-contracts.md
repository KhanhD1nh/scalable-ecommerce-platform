# 03 - API Contracts

API examples use `/api/v1` prefix through API Gateway.

## Auth APIs

### Register

`POST /api/v1/auth/register`

Request:

```json
{
  "email": "user@example.com",
  "password": "StrongPassword123!",
  "fullName": "Demo User"
}
```

Response:

```json
{
  "userId": "uuid",
  "email": "user@example.com",
  "fullName": "Demo User"
}
```

### Login

`POST /api/v1/auth/login`

Request:

```json
{
  "email": "user@example.com",
  "password": "StrongPassword123!"
}
```

Response:

```json
{
  "accessToken": "jwt",
  "refreshToken": "token",
  "expiresIn": 3600
}
```

### Refresh token

`POST /api/v1/auth/refresh`

## Product APIs

### Create product

`POST /api/v1/products`

Roles:

- `ADMIN`

Request:

```json
{
  "name": "Mechanical Keyboard",
  "description": "Hot-swappable keyboard",
  "categoryId": "uuid",
  "price": 129.99,
  "currency": "USD",
  "sku": "KEY-001"
}
```

### List products

`GET /api/v1/products?keyword=keyboard&categoryId=uuid&page=0&size=20&sort=price,asc`

### Get product detail

`GET /api/v1/products/{productId}`

### Update product

`PUT /api/v1/products/{productId}`

Roles:

- `ADMIN`

### Delete product

`DELETE /api/v1/products/{productId}`

Roles:

- `ADMIN`

## Inventory APIs

### Set stock

`PUT /api/v1/inventory/products/{productId}`

Roles:

- `ADMIN`

Request:

```json
{
  "availableQuantity": 100
}
```

### Get stock

`GET /api/v1/inventory/products/{productId}`

## Cart APIs

### Get cart

`GET /api/v1/cart`

### Add item

`POST /api/v1/cart/items`

Request:

```json
{
  "productId": "uuid",
  "quantity": 2
}
```

### Update item quantity

`PUT /api/v1/cart/items/{productId}`

Request:

```json
{
  "quantity": 3
}
```

### Remove item

`DELETE /api/v1/cart/items/{productId}`

### Clear cart

`DELETE /api/v1/cart`

## Order APIs

### Checkout

`POST /api/v1/orders`

Headers:

```text
Idempotency-Key: uuid
Authorization: Bearer jwt
```

Request:

```json
{
  "shippingAddressId": "uuid",
  "paymentMethod": "MOCK_CARD"
}
```

Response:

```json
{
  "orderId": "uuid",
  "status": "PENDING",
  "totalAmount": 259.98,
  "currency": "USD"
}
```

### Get order

`GET /api/v1/orders/{orderId}`

### List my orders

`GET /api/v1/orders?page=0&size=20`

### Cancel order

`POST /api/v1/orders/{orderId}/cancel`

## Payment APIs

Payment processing should normally be triggered by events. APIs below help with manual testing and future provider integration.

### Get payment

`GET /api/v1/payments/{paymentId}`

### Mock payment callback

`POST /api/v1/payments/mock-callback`

Request:

```json
{
  "orderId": "uuid",
  "result": "SUCCESS"
}
```

## Common error shape

```json
{
  "timestamp": "2026-07-21T10:00:00Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "Invalid request",
  "path": "/api/v1/orders",
  "traceId": "trace-id"
}
```

## Interactive API Documentation (Swagger / OpenAPI)

All REST microservices expose OpenAPI 3.0 specs through SpringDoc.

- **Servlet services**: Spring MVC services use `springdoc-openapi-starter-webmvc-ui` and expose `/v3/api-docs`. Local service-level Swagger UI can be enabled for development.
- **Reactive gateway**: Spring Cloud Gateway uses the WebFlux-compatible SpringDoc setup and proxies or aggregates service `/v3/api-docs` endpoints.
- **Gateway aggregation**: A unified Swagger UI is exposed at `http://localhost:8080/swagger-ui.html` for local development, with grouped OpenAPI definitions per service.
- **Production note**: Swagger UI should be protected or disabled in production-like environments.
