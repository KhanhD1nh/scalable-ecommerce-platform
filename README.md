# 🛒 Scalable E-Commerce Microservices Platform

<div align="center">

[![Hexagonal Architecture](https://img.shields.io/badge/Architecture-Hexagonal-purple?style=for-the-badge)](https://en.wikipedia.org/wiki/Hexagonal_architecture_(software))
[![CQRS Pattern](https://img.shields.io/badge/Pattern-CQRS-purple?style=for-the-badge)](https://martinfowler.com/bliki/CQRS.html)
[![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-green?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring_Cloud-2023.0-green?style=for-the-badge&logo=spring)](https://spring.io/projects/spring-cloud)
[![Kafka](https://img.shields.io/badge/Apache_Kafka-3.7-black?style=for-the-badge&logo=apachekafka)](https://kafka.apache.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=for-the-badge&logo=postgresql)](https://www.postgresql.org/)
[![Redis](https://img.shields.io/badge/Redis-7-red?style=for-the-badge&logo=redis)](https://redis.io/)
[![Docker](https://img.shields.io/badge/Docker-Compose-blue?style=for-the-badge&logo=docker)](https://docs.docker.com/compose/)
[![Grafana](https://img.shields.io/badge/Grafana-10.3-orange?style=for-the-badge&logo=grafana)](https://grafana.com/)
[![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)](LICENSE)

A production-grade, cloud-native e-commerce backend built with **Java 21**, **Spring Boot 3.3**, **Spring Cloud**, and an event-driven architecture powered by **Apache Kafka**.

**Project Repository**: [https://github.com/KhanhD1nh/scalable-ecommerce-platform](https://github.com/KhanhD1nh/scalable-ecommerce-platform)  
**Roadmap.sh Project Challenge**: [https://roadmap.sh/projects/scalable-ecommerce-platform](https://roadmap.sh/projects/scalable-ecommerce-platform)

[Architecture](#-architecture) • [Services](#-microservices-overview) • [Quick Start](#-quick-start) • [API Reference](#-api-reference) • [Monitoring](#-monitoring--observability) • [Testing](#-testing)

</div>

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Architecture](#-architecture)
- [Microservices Overview](#-microservices-overview)
- [Technology Stack](#-technology-stack)
- [Project Structure](#-project-structure)
- [Quick Start](#-quick-start)
- [Configuration](#-configuration)
- [API Reference](#-api-reference)
- [Event-Driven Flow](#-event-driven-flow)
- [Monitoring & Observability](#-monitoring--observability)
- [Testing](#-testing)
- [PM2 Process Management](#-pm2-process-management)
- [Load Testing](#-load-testing)
- [Production Readiness](#-production-readiness)

---

## 🌟 Overview

This project demonstrates a **production-grade, scalable e-commerce platform** built using modern microservices patterns:

- ✅ **9 Independent Microservices** — each owning its own data and business logic
- ✅ **Hexagonal Architecture (Ports & Adapters)** — strict separation of Pure Java Domain from Infrastructure/JPA (`order-service`, `inventory-service`, `payment-service`)
- ✅ **CQRS Pattern** — Command Handlers and Query Handlers (with readOnly projections) split for optimized read/write performance
- ✅ **Event-Driven Architecture** — loose coupling via Apache Kafka messaging
- ✅ **CQRS & Outbox Pattern** — reliable event publication without distributed transactions
- ✅ **Saga Choreography** — distributed transaction coordination for order fulfilment
- ✅ **API Gateway** — unified entry point with JWT-based authentication
- ✅ **Service Discovery** — dynamic service registration via Netflix Eureka
- ✅ **Full Observability Stack** — Prometheus metrics, Grafana dashboards, Zipkin distributed tracing
- ✅ **Production Monitoring** — pre-configured alert rules for `ServiceDown`, `HighLatency`, `HighErrorRate`, `JVMHeapPressure`

---

## 🏗️ Architecture

```
                          ┌─────────────────────────────┐
                          │         API Gateway          │
                          │  (Spring Cloud Gateway)      │
                          │    JWT Auth | Rate Limit      │
                          │     Port: 8080               │
                          └──────────────┬───────────────┘
                                         │ Route
          ┌──────────────────────────────┼──────────────────────────────────┐
          │                              │                                   │
 ┌────────▼────────┐          ┌──────────▼───────────┐           ┌──────────▼───────────┐
 │  User Service   │          │  Product Service     │           │  Inventory Service   │
 │  Port: 8081     │          │  Port: 8082          │           │  Port: 8083          │
 │  - Register     │          │  - CRUD Products     │           │  - Stock Management  │
 │  - Login (JWT)  │          │  - Categories        │           │  - Reserve / Commit  │
 │  - Roles        │          │  - Search            │           │  - Flyway Migrations │
 │  DB: PostgreSQL │          │  DB: PostgreSQL       │           │  DB: PostgreSQL      │
 └────────┬────────┘          └──────────────────────┘           └──────────────────────┘
          │                              │                                   │
 ┌────────▼────────┐          ┌──────────▼───────────┐           ┌──────────▼───────────┐
 │  Cart Service   │          │  Order Service       │           │  Payment Service     │
 │  Port: 8084     │          │  Port: 8085          │           │  Port: 8086          │
 │  - Add/Remove   │          │  - Create Orders     │           │  - Process Payments  │
 │  - View Cart    │          │  - Outbox Pattern    │           │  - SUCCEEDED/FAILED  │
 │  DB: Redis      │          │  DB: PostgreSQL      │           │  DB: PostgreSQL      │
 └────────┬────────┘          └──────────┬───────────┘           └──────────┬───────────┘
          │                              │                                   │
          └──────────────────────────────▼───────────────────────────────────┘
                                         │
                            ┌────────────▼────────────┐
                            │     Apache Kafka         │
                            │  (KRaft / No Zookeeper)  │
                            │   Topics:                │
                            │   - order-events         │
                            │   - payment-events       │
                            │   - notification-events  │
                            └────────────┬────────────┘
                                         │
                            ┌────────────▼────────────┐
                            │  Notification Service    │
                            │  Port: 8087              │
                            │  - Consumes Events       │
                            │  - Email / Push Notify   │
                            └─────────────────────────┘

Service Discovery: Netflix Eureka (Port: 8761)
Monitoring: Prometheus (9090) → Grafana (3000) | Zipkin (9411)
```

---

## 🧩 Microservices Overview

| Service | Port | Description | Database | Key Features |
|---|---|---|---|---|
| **API Gateway** | `8080` | Unified entry point | — | JWT Auth, Routing, Rate Limiting |
| **Service Registry** | `8761` | Service discovery | — | Netflix Eureka Server |
| **User Service** | `8081` | Auth & User management | PostgreSQL | Register, Login, JWT, Roles |
| **Product Service** | `8082` | Product & Category catalogue | PostgreSQL | CRUD, Search |
| **Inventory Service** | `8083` | Stock management | PostgreSQL | Reserve, Commit, Rollback (Saga) |
| **Cart Service** | `8084` | Shopping cart | **Redis** | Add, Remove, View Cart |
| **Order Service** | `8085` | Order lifecycle | PostgreSQL | Outbox Pattern, Saga Orchestration |
| **Payment Service** | `8086` | Payment processing | PostgreSQL | SUCCEEDED / FAILED states |
| **Notification Service** | `8087` | Event-driven notifications | — | Kafka Consumer, Email/Push |

---

## 🛠️ Technology Stack

### Core Framework
| Technology | Version | Purpose |
|---|---|---|
| Java | 21 (LTS) | Language |
| Spring Boot | 3.3.x | Service framework |
| Spring Cloud | 2023.0.x | Cloud-native capabilities |
| Spring Cloud Gateway | 4.x | API Gateway |
| Spring Cloud Netflix Eureka | 4.x | Service Discovery |
| Spring Security | 6.x | Authentication & Authorization |

### Data Storage
| Technology | Version | Usage |
|---|---|---|
| PostgreSQL | 16 | Primary relational database (5 services) |
| Redis | 7 | Cart storage (in-memory, sub-millisecond) |
| Flyway | 10.x | Database schema migrations |
| Spring Data JPA | 3.x | ORM layer |
| Spring Data Redis | 3.x | Redis integration |

### Messaging & Events
| Technology | Version | Usage |
|---|---|---|
| Apache Kafka | 3.7 (KRaft) | Event streaming |
| Spring Kafka | 3.x | Kafka integration |
| Outbox Pattern | — | Reliable event publishing |
| Saga Choreography | — | Distributed transactions |

### Security
| Technology | Usage |
|---|---|
| JWT (JSON Web Tokens) | Stateless authentication |
| BCrypt | Password hashing |
| Spring Security | Route protection |
| Role-Based Access Control (RBAC) | `ROLE_USER`, `ROLE_ADMIN` |

### Observability
| Technology | Version | Usage |
|---|---|---|
| Prometheus | 2.50 | Metrics collection |
| Grafana | 10.3 | Dashboards & visualization |
| Micrometer | 1.13 | Metrics instrumentation |
| Zipkin | 3.x | Distributed tracing |
| Spring Boot Actuator | 3.x | Health checks & metrics endpoint |

### DevOps & Tooling
| Technology | Usage |
|---|---|
| Docker + Docker Compose | Container orchestration |
| PM2 | Node.js-style process management for JVM services |
| Maven 3.9 | Build tool (multi-module project) |
| Rest Assured | E2E API testing |
| JUnit 5 | Unit & integration testing |

---

## 📁 Project Structure

```
scalable-ecommerce-platform/
│
├── 📦 common/                          # Shared library (DTOs, Events, Utilities)
│   └── src/main/java/com/khanhd1nh/common/
│       ├── event/
│       │   ├── EventEnvelope.java      # Generic event wrapper with traceId, eventId, timestamp
│       │   ├── OrderEvent.java
│       │   ├── PaymentEvent.java
│       │   └── NotificationEvent.java
│       └── exception/
│           └── GlobalExceptionHandler.java
│
├── 🌐 api-gateway/                     # Spring Cloud Gateway (Port: 8080)
│   └── src/main/
│       ├── java/com/khanhd1nh/gateway/
│       │   ├── filter/JwtAuthenticationFilter.java
│       │   └── config/GatewaySecurityConfig.java
│       └── resources/application.yml
│
├── 🗂️ service-registry/               # Netflix Eureka Server (Port: 8761)
│
├── 👤 user-service/                    # Auth & User Management (Port: 8081)
│   └── src/main/java/com/khanhd1nh/user/
│       ├── controller/AuthController.java
│       ├── service/UserService.java
│       ├── domain/{User,Role}.java
│       └── security/JwtUtil.java
│
├── 🛍️ product-service/                 # Product Catalogue (Port: 8082)
│   └── src/main/java/com/khanhd1nh/product/
│       ├── controller/{ProductController,CategoryController}.java
│       ├── service/ProductService.java
│       └── domain/{Product,Category}.java
│
├── 📦 inventory-service/               # Stock Management (Hexagonal + CQRS) (Port: 8083)
│   └── src/main/java/com/khanhd1nh/inventory/
│       ├── domain/                     # Pure Java Domain Model & Ports
│       │   ├── model/{InventoryItem,InventoryReservation,ReservationStatus}.java
│       │   └── port/out/InventoryPersistencePort.java
│       ├── application/                # Command & Query Handlers
│       │   ├── command/InventoryCommandHandler.java
│       │   └── query/GetStockQueryHandler.java
│       └── adapter/                    # Adapters (Web Controllers & JPA Persistence)
│           ├── in/web/{InventoryCommandController,InventoryQueryController}.java
│           └── out/persistence/InventoryPersistenceAdapter.java
│
├── 🛒 cart-service/                    # Redis Shopping Cart (Port: 8084)
│   └── src/main/java/com/khanhd1nh/cart/
│       ├── controller/CartController.java
│       ├── service/CartService.java
│       └── config/RedisConfig.java
│
├── 📋 order-service/                   # Order Lifecycle (Hexagonal + CQRS + Outbox) (Port: 8085)
│   └── src/main/java/com/khanhd1nh/order/
│       ├── domain/                     # Pure Java Aggregate Root & Ports
│       │   ├── model/{Order,OrderItem,OrderStatus}.java
│       │   └── port/{in,out}/          # Use Case Interfaces & Persistence Ports
│       ├── application/                # Command Handlers & Query Projections (OrderView)
│       │   ├── command/{CreateOrderCommandHandler,CancelOrderCommandHandler}.java
│       │   └── query/{GetOrderByIdQueryHandler,GetUserOrdersQueryHandler,OrderView}.java
│       └── adapter/                    # Web & Persistence Adapters
│           ├── in/web/{OrderCommandController,OrderQueryController}.java
│           └── out/persistence/{OrderPersistenceAdapter,OrderMapper,entity/}.java
│
├── 💳 payment-service/                 # Payment Processing (Hexagonal + CQRS) (Port: 8086)
│   └── src/main/java/com/khanhd1nh/payment/
│       ├── domain/                     # Pure Domain & Gateway Port (PaymentGatewayPort)
│       │   ├── model/{Payment,PaymentStatus}.java
│       │   └── port/out/{PaymentPersistencePort,PaymentGatewayPort}.java
│       ├── application/                # ProcessPayment & GetPayment Handlers
│       │   ├── command/ProcessPaymentCommandHandler.java
│       │   └── query/GetPaymentQueryHandler.java
│       └── adapter/                    # Controllers & Mock/Stripe Gateway Adapters
│           ├── in/web/{PaymentCommandController,PaymentQueryController}.java
│           └── out/{gateway/MockPaymentGatewayAdapter,persistence/}.java
│
├── 🔔 notification-service/            # Event-Driven Notifications (Port: 8087)
│   └── src/main/java/com/khanhd1nh/notification/
│       ├── kafka/NotificationEventConsumer.java
│       └── service/NotificationService.java
│
├── 🧪 api-tests/                       # End-to-End API Test Suite
│   └── src/test/java/com/khanhd1nh/apitests/
│       ├── E2EEcommerceFlowTest.java   # Full E2E happy path: Register → Order → Pay
│       └── EcommerceFlowIntegrationTest.java
│
├── 🏗️ infra/                           # Infrastructure Configuration
│   ├── prometheus/
│   │   ├── prometheus.yml              # Prometheus scrape config (8 service targets)
│   │   └── alert_rules.yml            # 5 production alert rules
│   └── grafana/
│       ├── dashboards/
│       │   └── spring-boot-observability.json  # Pre-built production dashboard
│       └── provisioning/
│           ├── datasources/prometheus.yaml
│           └── dashboards/dashboards.yaml
│
├── 📖 plan/                            # Architecture Decision Records
│   ├── README.md
│   ├── 01-requirements.md
│   ├── 02-architecture.md
│   ├── 03-domain-model.md
│   ├── 04-api-design.md
│   ├── 05-messaging-events.md
│   ├── 06-implementation-roadmap.md
│   └── 09-observability-and-monitoring.md
│
├── 🐳 docker-compose.yml               # Full infrastructure stack
├── ⚙️ ecosystem.config.js              # PM2 process management config
├── 🚀 start_pm2.bat                    # One-click PM2 launcher (Windows)
├── 🔬 run_production_simulation.js     # Production traffic simulation (15+ scenarios)
├── 📊 generate_traffic.js              # Continuous traffic generator for Grafana
└── pom.xml                             # Maven multi-module root POM
```

---

## 🚀 Quick Start

### Prerequisites

Ensure the following tools are installed:

| Tool | Min Version | Install |
|---|---|---|
| JDK | 21 | [OpenJDK](https://openjdk.org/) |
| Maven | 3.9+ | [Apache Maven](https://maven.apache.org/) |
| Docker | 24+ | [Docker Desktop](https://www.docker.com/products/docker-desktop/) |
| Docker Compose | 2.x | Bundled with Docker Desktop |
| Node.js | 18+ | [Node.js](https://nodejs.org/) (for PM2 & load scripts) |
| PM2 | latest | `npm install -g pm2` |

---

### Step 1 — Clone the Repository

```bash
git clone https://github.com/KhanhD1nh/scalable-ecommerce-platform.git
cd scalable-ecommerce-platform
```

### Step 2 — Configure Environment Variables

```bash
# Copy the environment template
cp .env.example .env

# Edit .env as needed (defaults work out-of-the-box for local dev)
```

`.env.example` defaults:
```env
POSTGRES_DB=ecommerce
POSTGRES_USER=ecommerce
POSTGRES_PASSWORD=ecommerce
POSTGRES_PORT=5432

REDIS_PORT=6379
KAFKA_PORT=9092
KAFKA_UI_PORT=8090

JWT_SECRET=your-super-secret-jwt-key-change-in-production
JWT_EXPIRATION_MS=86400000
```

### Step 3 — Start Infrastructure Services

```bash
# Start all Docker infrastructure: PostgreSQL, Redis, Kafka, Kafka UI, Prometheus, Grafana, Zipkin
docker compose up -d
```

Verify all containers are running:
```bash
docker compose ps
```

Expected output:
```
NAME                       STATUS
ecommerce-postgres         Up (healthy)
ecommerce-redis            Up (healthy)
ecommerce-kafka            Up
ecommerce-kafka-ui         Up
ecommerce-prometheus       Up
ecommerce-grafana          Up
ecommerce-zipkin           Up
```

### Step 4 — Build All Microservices

```bash
mvn clean package -DskipTests
```

### Step 5 — Start All Microservices

**Option A: Using PM2 (Recommended)**

```bash
# Windows
start_pm2.bat

# Or directly:
npm install -g pm2
pm2 start ecosystem.config.js
pm2 status       # View status of all 9 services
pm2 logs         # Stream all logs
pm2 monit        # Real-time process monitor
```

**Option B: Manual start** (run each in a separate terminal)

```bash
java -jar service-registry/target/service-registry-*.jar
java -jar user-service/target/user-service-*.jar
java -jar product-service/target/product-service-*.jar
java -jar inventory-service/target/inventory-service-*.jar
java -jar cart-service/target/cart-service-*.jar
java -jar order-service/target/order-service-*.jar
java -jar payment-service/target/payment-service-*.jar
java -jar notification-service/target/notification-service-*.jar
java -jar api-gateway/target/api-gateway-*.jar
```

### Step 6 — Verify Everything is Running

```bash
# Check all 9 services are registered with Eureka
curl http://localhost:8761

# Check API Gateway health
curl http://localhost:8080/actuator/health

# Check Prometheus scrape targets (should show 8/8 UP)
curl http://localhost:9090/api/v1/targets
```

---

## ⚙️ Configuration

### Service Ports

| Service | Port |
|---|---|
| API Gateway | `8080` |
| User Service | `8081` |
| Product Service | `8082` |
| Inventory Service | `8083` |
| Cart Service | `8084` |
| Order Service | `8085` |
| Payment Service | `8086` |
| Notification Service | `8087` |
| Eureka Server | `8761` |

### Infrastructure Ports

| Infrastructure | Port |
|---|---|
| PostgreSQL | `5432` |
| Redis | `6379` |
| Kafka (external) | `9092` |
| Kafka UI | `8090` |
| Prometheus | `9090` |
| Grafana | `3000` |
| Zipkin | `9411` |

### Common `application.yml` Properties

All microservices register automatically with Eureka and expose Prometheus metrics via Spring Actuator:

```yaml
spring:
  application:
    name: <service-name>
  datasource:
    url: jdbc:postgresql://localhost:5432/ecommerce
    username: ${POSTGRES_USER:ecommerce}
    password: ${POSTGRES_PASSWORD:ecommerce}

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/

management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus,metrics
  metrics:
    tags:
      application: ${spring.application.name}
```

---

## 📡 API Reference

All API calls are routed through the **API Gateway at `http://localhost:8080`**.

### Authentication

#### Register a new user
```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePassword123!",
  "fullName": "John Doe"
}
```

**Response `200 OK`:**
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6"
}
```

#### Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePassword123!"
}
```

---

### Products

#### Create product *(requires JWT)*
```http
POST /api/v1/products
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Wireless Mechanical Keyboard",
  "description": "Compact 75% layout, tactile switches",
  "price": 129.99,
  "categoryId": "uuid-of-category",
  "imageUrl": "https://example.com/keyboard.jpg"
}
```

#### List all products
```http
GET /api/v1/products
```

#### Get product by ID
```http
GET /api/v1/products/{productId}
```

---

### Inventory

#### Set product stock *(requires JWT)*
```http
POST /api/v1/inventory/set
Authorization: Bearer <token>
Content-Type: application/json

{
  "productId": "uuid-of-product",
  "availableQuantity": 100
}
```

#### Reserve stock for an order
```http
POST /api/v1/inventory/reserve
Authorization: Bearer <token>
Content-Type: application/json

{
  "orderId": "uuid-of-order",
  "items": [
    { "productId": "uuid-of-product", "quantity": 2 }
  ]
}
```

---

### Cart

#### Add item to cart *(requires JWT)*
```http
POST /api/v1/cart/items
Authorization: Bearer <token>
Content-Type: application/json

{
  "productId": "uuid-of-product",
  "quantity": 2
}
```

#### View cart
```http
GET /api/v1/cart
Authorization: Bearer <token>
```

#### Clear cart
```http
DELETE /api/v1/cart
Authorization: Bearer <token>
```

---

### Orders

#### Create order *(requires JWT)*
```http
POST /api/v1/orders
Authorization: Bearer <token>
Content-Type: application/json

{
  "items": [
    { "productId": "uuid", "quantity": 2, "unitPrice": 129.99 }
  ],
  "totalAmount": 259.98
}
```

**Response `201 Created`:**
```json
{
  "orderId": "uuid-of-new-order",
  "status": "PENDING",
  "totalAmount": 259.98,
  "createdAt": "2024-07-22T10:00:00Z"
}
```

---

### Payments

#### Process payment *(requires JWT)*
```http
POST /api/v1/payments/process
Authorization: Bearer <token>
Content-Type: application/json

{
  "orderId": "uuid-of-order",
  "amount": 259.98,
  "paymentMethod": "CREDIT_CARD"
}
```

---

## ⚡ Event-Driven Flow

The platform uses a **Saga Choreography** pattern via Kafka to coordinate the complete order lifecycle without distributed 2PC transactions:

```
User Places Order
      │
      ▼
[Order Service]  ──publishes──► order-events  (ORDER_CREATED)
      │                               │
      │                               ▼
      │                    [Inventory Service]  ─► reserve stock
      │                               │
      │                               ├──publishes──► order-events (STOCK_RESERVED)
      │                               │
      │                               ▼
      │                    [Payment Service]   ─► process payment
      │                               │
      │                        ┌──────┴──────┐
      │                        │             │
      │                  SUCCEEDED        FAILED
      │                        │             │
      │                   publishes      publishes
      │                payment-events   payment-events
      │                (PAYMENT_SUCCEEDED) (PAYMENT_FAILED)
      │                        │             │
      │                        ▼             ▼
      │              [Order Service]  [Inventory Service]
      │              (COMPLETED)       (rollback stock)
      │                        │
      │                        ▼
      │              [Notification Service]
      │              ◄── consumes notification-events
      │                  (ORDER_CONFIRMED email/push)
      ▼
Order Fulfilled ✅
```

### Kafka Topics

| Topic | Producer | Consumer | Events |
|---|---|---|---|
| `order-events` | Order Service | Inventory, Payment, Notification | `ORDER_CREATED`, `STOCK_RESERVED`, `ORDER_COMPLETED`, `ORDER_CANCELLED` |
| `payment-events` | Payment Service | Order Service | `PAYMENT_SUCCEEDED`, `PAYMENT_FAILED` |
| `notification-events` | Multiple | Notification Service | `ORDER_CONFIRMED`, `PAYMENT_RECEIPT` |

### EventEnvelope Structure

All Kafka messages are wrapped in a standardised `EventEnvelope<T>` record:

```java
public record EventEnvelope<T>(
    UUID eventId,        // Unique event ID (idempotency)
    String eventType,    // e.g. "ORDER_CREATED"
    String aggregateId,  // e.g. orderId
    String producer,     // e.g. "order-service"
    Instant timestamp,   // UTC timestamp
    String traceId,      // Zipkin distributed trace ID
    T payload            // Typed event payload
)
```

---

## 📊 Monitoring & Observability

### Dashboard URLs

| Tool | URL | Login |
|---|---|---|
| **Grafana Production Dashboard** | [http://localhost:3000/d/ecommerce-prod-dashboard](http://localhost:3000/d/ecommerce-prod-dashboard) | `admin` / `admin` |
| **Prometheus Metrics & Alerts** | [http://localhost:9090/alerts](http://localhost:9090/alerts) | — |
| **Kafka UI** | [http://localhost:8090](http://localhost:8090) | — |
| **Eureka Registry** | [http://localhost:8761](http://localhost:8761) | — |
| **Zipkin Distributed Tracing** | [http://localhost:9411](http://localhost:9411) | — |

---

### Grafana Production Dashboard

The pre-provisioned dashboard (`infra/grafana/dashboards/spring-boot-observability.json`) ships with **5 monitoring rows**:

| Row | Panels | Metrics |
|---|---|---|
| **1. System Overview** | Online Services count, Up/Down timeline | `up{job="ecommerce-microservices"}` |
| **2. API Traffic (RED)** | Throughput (RPS), P95 / P99 Latency | `http_server_requests_seconds_*` |
| **3. JVM Heap & Threads** | Heap Used vs Max, Live Thread count | `jvm_memory_*`, `jvm_threads_*` |
| **4. HikariCP DB Pool** | Active Connections, Pending Requests | `hikaricp_connections_*` |
| **5. Message Queue** | Kafka Consumer Lag, Message Throughput | `kafka_consumer_*` |

The dashboard **auto-refreshes every 5 seconds** and defaults to a **15-minute sliding window**.

---

### Prometheus Alert Rules

5 production-grade alert rules are pre-configured in `infra/prometheus/alert_rules.yml`:

| Alert | Condition | Severity | Duration |
|---|---|---|---|
| `ServiceDown` | Any microservice unreachable | 🔴 **CRITICAL** | 30s |
| `HighHttp5xxErrorRate` | 5xx error rate > 5% | 🟡 **WARNING** | 60s |
| `HighP99ResponseLatency` | P99 latency > 2.0s | 🟡 **WARNING** | 120s |
| `HighJVMHeapMemoryUsage` | JVM Heap > 85% | 🟡 **WARNING** | 180s |
| `DBPoolPendingConnections` | Pending DB connections > 0 | 🔴 **CRITICAL** | 60s |

---

### Health Check Endpoints

All services expose Spring Actuator endpoints:

```bash
curl http://localhost:8081/actuator/health    # User Service
curl http://localhost:8082/actuator/health    # Product Service
curl http://localhost:8083/actuator/health    # Inventory Service
curl http://localhost:8084/actuator/health    # Cart Service
curl http://localhost:8085/actuator/health    # Order Service
curl http://localhost:8086/actuator/health    # Payment Service
curl http://localhost:8087/actuator/health    # Notification Service

# Prometheus metrics endpoint (scraped every 5s by Prometheus)
curl http://localhost:8081/actuator/prometheus
```

---

## 🧪 Testing

### Run E2E API Tests (15 test cases)

```bash
mvn test -pl api-tests
```

The E2E test suite performs a **complete, realistic order flow**:
1. Register new user
2. Login and acquire JWT token
3. Create product category
4. Create product
5. Set inventory stock
6. Add product to cart
7. Create order from cart
8. Reserve inventory
9. Process payment (`SUCCEEDED`)
10. Commit inventory
11. Send notification
12. Verify order `COMPLETED` status
13. Verify inventory decremented
14. Verify cart cleared
15. Verify Kafka events published

### Run Unit Tests for Specific Service

```bash
mvn test -pl inventory-service
mvn test -pl user-service
mvn test -pl order-service
```

### Run All Tests

```bash
mvn test
```

---

## ⚙️ PM2 Process Management

PM2 manages all 9 microservices as a process group, providing:
- **Auto-restart** on crash
- **Log aggregation** across all services
- **Memory & CPU monitoring** via `pm2 monit`
- **Graceful rolling restarts**

```bash
# Start all microservices
pm2 start ecosystem.config.js

# View status of all processes
pm2 status

# Real-time log streaming
pm2 logs

# Real-time CPU/Memory monitoring dashboard
pm2 monit

# Restart a specific service
pm2 restart order-service

# Stop all services
pm2 stop all

# Delete all processes from PM2 registry
pm2 delete all
```

**`ecosystem.config.js`** defines each service with:
- JVM command & classpath
- Environment variables
- Auto-restart strategy
- Max memory threshold (1GB per service)
- Log file paths

---

## 🔬 Load Testing & Traffic Simulation

### Production Simulation Script

`run_production_simulation.js` simulates **15+ production scenarios** concurrently:

```bash
# Simulate mixed traffic for 30 seconds
node run_production_simulation.js 30

# Simulate for 60 seconds (better for Grafana graphs)
node run_production_simulation.js 60
```

**Scenarios included:**

| # | Scenario | Expected HTTP Status |
|---|---|---|
| 1 | Register new user | `200 OK` |
| 2 | Login with correct credentials | `200 OK` |
| 3 | Create product category | `201 Created` |
| 4 | Create product | `201 Created` |
| 5 | List all products | `200 OK` |
| 6 | Set inventory stock | `200 OK` |
| 7 | Add to cart | `200 OK` |
| 8 | View cart | `200 OK` |
| 9 | Request without JWT token | `401 Unauthorized` |
| 10 | Request with invalid JWT token | `401 Unauthorized` |
| 11 | Login with wrong password | `401 Unauthorized` |
| 12 | Register with invalid email format | `400 Bad Request` |
| 13 | Create product with negative price | `400 Bad Request` |
| 14 | Get non-existent product | `404 Not Found` |
| 15 | Call non-existent route | `404 Not Found` |

Sample output:
```
📊 SIMULATION COMPLETE (Executed 73 test cycles)
TOTAL REQUESTS SENT: 876
   - 🟢 2xx Success:     154 (17.6%)
   - 🟡 4xx Client Err:  584 (66.7%)
   - 🔴 5xx Server Err:  138 (15.8%)
```

### Continuous Traffic Generator

For real-time Grafana graph updates:
```bash
node generate_traffic.js
```
Sends ~2,980 requests to API Gateway continuously, populating all Grafana panels with live data.

---

## 🏭 Production Readiness

### What's Implemented

| Feature | Status | Details |
|---|---|---|
| JWT Authentication | ✅ | Stateless, RS256/HS512 |
| Service Discovery | ✅ | Netflix Eureka with heartbeat |
| Database Migrations | ✅ | Flyway versioned migrations |
| Outbox Pattern | ✅ | Reliable Kafka event publishing |
| Saga Choreography | ✅ | Distributed order transaction |
| Health Checks | ✅ | Spring Actuator + Docker HEALTHCHECK |
| Metrics Collection | ✅ | Micrometer → Prometheus |
| Pre-built Dashboards | ✅ | Grafana 10.3 provisioned |
| Alert Rules | ✅ | 5 production alert rules |
| Distributed Tracing | ✅ | Zipkin + Brave |
| Process Management | ✅ | PM2 ecosystem |
| E2E Test Suite | ✅ | 15 tests, 100% pass |

### Recommended Before Going to Real Production

| Enhancement | Recommendation |
|---|---|
| **HTTPS / TLS** | Add Let's Encrypt or ACM certificates to the gateway |
| **Secrets Management** | Use HashiCorp Vault or AWS Secrets Manager instead of `.env` |
| **Horizontal Scaling** | Deploy services to Kubernetes (HPA based on RPS) |
| **DB Connection Pooling** | PgBouncer in front of PostgreSQL |
| **Kafka Replication** | Increase `replication.factor` to 3 for HA |
| **Alert Notifications** | Wire Grafana alerts to Slack / PagerDuty / email |
| **CI/CD Pipeline** | GitHub Actions with `mvn test` + Docker build + Helm deploy |
| **Rate Limiting** | Add `spring-cloud-gateway-mvc` rate limiter per user/IP |

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feat/your-feature-name`
3. Make your changes and write tests
4. Run the full test suite: `mvn test`
5. Commit: `git commit -m "feat: description of your feature"`
6. Push: `git push origin feat/your-feature-name`
7. Open a Pull Request

---

## 📄 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

---

## 👨‍💻 Author

**KhanhD1nh**
- GitHub: [@KhanhD1nh](https://github.com/KhanhD1nh)

---

<div align="center">
Built with ❤️ using Java 21 · Spring Boot 3.3 · Apache Kafka · PostgreSQL · Redis · Docker · Grafana
</div>
