# Scalable E-Commerce Platform

Java 21 and Spring Boot 3.x multi-module backend for the roadmap.sh scalable e-commerce platform project.

## Documentation first

Read `AGENTS.md` before changing the project. The source plan lives in `plan/` and must be updated with code changes that affect architecture, APIs, schemas, workflows, events or tests.

## Modules

- `common`: shared API and event models.
- `service-registry`: Eureka service registry for local development.
- `api-gateway`: Spring Cloud Gateway entrypoint.
- `user-service`: auth, users, roles and tokens.
- `product-service`: categories, products and product cache.
- `inventory-service`: stock, reservations and inventory events.
- `cart-service`: Redis-backed shopping cart.
- `order-service`: checkout and order Saga orchestration.
- `payment-service`: mock payment processing and payment events.
- `notification-service`: notification consumers and audit logs.
- `api-tests`: REST Assured black-box API automation tests.

## Local infrastructure

Copy local environment defaults:

```bash
cp .env.example .env
```

Start infrastructure:

```bash
docker compose up -d
```

## Build

Requires Java 21 and Maven 3.6.3+.

```bash
mvn clean verify
```

Run API automation tests after the application stack is running:

```bash
mvn -pl api-tests verify
```

## Version baseline

The Maven baseline uses Spring Boot 3.5.x and Spring Cloud 2025.0.x because the plan requires Spring Boot 3.x and Spring Cloud 2025.0.x is the compatible train for Spring Boot 3.5.x.
