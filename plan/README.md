# Scalable E-Commerce Platform - Project Documentation

This documentation summarizes the project execution plan based on:

https://roadmap.sh/projects/scalable-ecommerce-platform

The goal is to build a scalable e-commerce backend platform using Java 21, Spring Boot 3.x, Microservices, Docker, Message Brokers (Kafka), Caching (Redis), Observability, and CI/CD.

## Documentation Structure

- [01-project-scope.md](./01-project-scope.md): Project scope, goals, non-goals, and completion criteria.
- [02-architecture.md](./02-architecture.md): System architecture, service boundaries, and tech stack.
- [03-api-contracts.md](./03-api-contracts.md): Minimum API contracts for each microservice.
- [04-data-model.md](./04-data-model.md): Primary entities/schemas and data ownership.
- [05-workflows.md](./05-workflows.md): Business workflows, Saga patterns, payment, inventory, and notification flows.
- [06-implementation-roadmap.md](./06-implementation-roadmap.md): Implementation roadmap by phase.
- [07-verification-plan.md](./07-verification-plan.md): Verification plan, acceptance checklist, and demo workflow.
- [08-test-strategy.md](./08-test-strategy.md): Unit testing, integration testing, API automation test strategy, and CI.
- [09-observability-and-monitoring.md](./09-observability-and-monitoring.md): Observability & Monitoring specification (Prometheus, Grafana, Distributed Tracing Zipkin/Tempo, Actuator & Kafka UI).

## Core Architectural Decisions

- Repository: Monorepo, Maven multi-module.
- Maven Group ID: `com.khanhd1nh`
- Language: Java 21 LTS.
- Framework: Spring Boot 3.x, Spring Cloud.
- Local Runtime: Docker Compose.
- Architecture Style: Microservices backend-first.
- Database Strategy: Database per service (implemented via PostgreSQL schemas for local development).
- Communication:
  - Synchronous: REST via API Gateway and service-to-service clients.
  - Asynchronous: Kafka domain events for Order, Payment, Inventory, and Notification workflows.

## Minimum Viable Product (MVP) Requirements

The MVP is considered complete when the following end-to-end flow runs successfully via `docker compose up --build`:

1. Register and authenticate user.
2. Obtain JWT access token.
3. Create and search products.
4. Add items to shopping cart.
5. Checkout cart to create an order.
6. Reserve inventory stock.
7. Process mock payment.
8. Update order status.
9. Dispatch asynchronous notification events.
10. Expose structured logs, health checks, and basic metrics.
