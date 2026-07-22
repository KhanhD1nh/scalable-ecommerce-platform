# 09 - Observability and Monitoring Specification

This document defines the architecture, standards, and implementation roadmap for **Monitoring, Logging, and Distributed Tracing** across the `scalable-ecommerce-platform` Microservices system.

---

## 1. Observability Architecture Overview (The 3 Pillars)

The observability stack is built around three core pillars:

```
                      +------------------------------------------+
                      |         Grafana Central Dashboard        |
                      +--------------------+---------------------+
                                           |
           +-------------------------------+-------------------------------+
           |                               |                               |
           v                               v                               v
+---------------------+         +---------------------+         +---------------------+
|   Prometheus Engine |         |   Loki / ELK Log    |         | Tempo / Zipkin Engine|
|      (Metrics)      |         |      (Logs)         |         |     (Tracing)       |
+----------+----------+         +----------+----------+         +----------+----------+
           ^                               ^                               ^
           | Pull (/actuator)              | Push / Log File               | OTLP / Zipkin
+----------+-------------------------------+-------------------------------+----------+
|                        Microservices (Spring Boot 3.x)                              |
| - Spring Boot Actuator  - Micrometer Prometheus  - Micrometer Tracing  - Logback JSON |
+-------------------------------------------------------------------------------------+
```

1. **Metrics**: **Prometheus** for metrics collection and **Grafana** for visualization (RPS, Latency P95/P99, CPU/RAM, JVM Heap, DB Connection Pools, Kafka Consumer Lag).
2. **Distributed Tracing**: **Micrometer Tracing + OpenTelemetry / Zipkin (or Grafana Tempo)** to trace request execution across HTTP Gateway and Kafka Event Bus via `traceId` and `spanId`.
3. **Structured Logging**: Logback outputs **JSON-formatted structured logs** carrying `traceId` & `spanId`, prepared for ingestion by Grafana Loki or ElasticStack.

---

## 2. Monitoring Components & Admin URLs

### 2.1. Currently Available Out-of-the-Box (Local Environment):

| Component | Local URL | Purpose & Functionality |
|---|---|---|
| **Service Registry (Eureka)** | `http://localhost:8761` | Monitors live/health status of all 9 microservices, IP addresses, ports, and instance status (`UP`/`DOWN`). |
| **Kafka UI** | `http://localhost:8090` | Monitors Kafka Topics (`order-events`, `payment-events`, etc.), reads messages in real-time, tracks Consumer Group Lag. |
| **Spring Boot Actuator Health** | `http://localhost:8080/actuator/health` | Automated health checks for each service (DB connectivity, Redis ping, Disk space). |
| **Prometheus Metrics Stream** | `http://localhost:8080/actuator/prometheus` | Exports raw metrics in OpenMetrics format for Prometheus scraping. |

---

## 3. Configuration Specification for Production & Local Stack

### 3.1. Spring Boot Microservice Configuration (`pom.xml` & `application.yml`)

To enable full observability metrics across all business microservices, declare these dependencies in `common` or individual service `pom.xml` files:

```xml
<!-- Spring Boot Actuator -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>

<!-- Prometheus Metrics Exporter -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>

<!-- Micrometer Distributed Tracing (Brave / Zipkin) -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-brave</artifactId>
</dependency>
<dependency>
    <groupId>io.zipkin.reporter2</groupId>
    <artifactId>zipkin-reporter-brave</artifactId>
</dependency>
```

Add the following to `application.yml`:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus,metrics
  endpoint:
    health:
      show-details: always
  metrics:
    tags:
      application: ${spring.application.name}
    distribution:
      percentiles-histogram:
        http.server.requests: true
  tracing:
    sampling:
      probability: 1.0 # Sample 100% of traces in Dev/Staging environments
```

---

## 4. Docker Compose Setup for Monitoring Stack (`docker-compose.yml`)

Include the following services in `docker-compose.yml` to run the full monitoring stack locally:

```yaml
  prometheus:
    image: prom/prometheus:v2.50.1
    container_name: ecommerce-prometheus
    ports:
      - "9090:9090"
    volumes:
      - ./infra/prometheus/prometheus.yml:/etc/prometheus/prometheus.yml
    restart: unless-stopped

  grafana:
    image: grafana/grafana:10.3.3
    container_name: ecommerce-grafana
    ports:
      - "3000:3000"
    environment:
      - GF_SECURITY_ADMIN_PASSWORD=admin
    volumes:
      - grafana-data:/var/lib/grafana
    depends_on:
      - prometheus
    restart: unless-stopped

  zipkin:
    image: openzipkin/zipkin:3.0.6
    container_name: ecommerce-zipkin
    ports:
      - "9411:9411"
    restart: unless-stopped

volumes:
  grafana-data:
```

### Prometheus Configuration File (`infra/prometheus/prometheus.yml`):

```yaml
global:
  scrape_interval: 5s

scrape_configs:
  - job_name: 'ecommerce-microservices'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets:
          - 'host.docker.internal:8080' # api-gateway
          - 'host.docker.internal:8081' # user-service
          - 'host.docker.internal:8082' # product-service
          - 'host.docker.internal:8083' # inventory-service
          - 'host.docker.internal:8084' # cart-service
          - 'host.docker.internal:8085' # order-service
          - 'host.docker.internal:8086' # payment-service
          - 'host.docker.internal:8087' # notification-service
```

---

## 5. Grafana Dashboards & Key Alerting Metrics

Upon accessing Grafana (`http://localhost:3000`), import Dashboard ID `11378` (Spring Boot Statistics) or configure these primary panels:

1. **System Throughput (RPS)**:
   - Metric: `sum(rate(http_server_requests_seconds_count[1m])) by (application, status)`
2. **Latency Distribution (P95, P99)**:
   - Metric: `histogram_quantile(0.95, sum(rate(http_server_requests_seconds_bucket[1m])) by (le, application))`
3. **Database Connection Pool Status (HikariCP)**:
   - Metric: `hikaricp_connections_active`, `hikaricp_connections_pending`
4. **JVM Memory & Virtual Threads**:
   - Metric: `jvm_memory_used_bytes`, `jvm_threads_live_threads`
5. **Kafka Consumer Lag (Async Saga Monitoring)**:
   - Metric: `kafka_consumergroup_lag` (Alert when consumer lag exceeds 1000 messages).

---

## 6. Maintenance & Troubleshooting Workflow

When troubleshooting production issues or performing system maintenance, follow this 4-step diagnostic procedure:

1. **Step 1 (Alert & Detection)**: Check the Grafana Dashboard to identify services experiencing elevated latency or HTTP 5xx errors.
2. **Step 2 (Service Health Verification)**: Inspect Service Registry Eureka (`:8761`) & Actuator Health (`:port/actuator/health`) to verify Database, Redis, and Kafka cluster connectivity.
3. **Step 3 (Request Tracing)**: Extract the `traceId` from application logs or Grafana/Zipkin UI (`:9411`) to inspect end-to-end request latency across microservices.
4. **Step 4 (Kafka Message Queue Audit)**: Access Kafka UI (`:8090`) to inspect whether any domain events are delayed or trapped in Retry / Dead-Letter Queue (DLQ) topics.
