# 01 - Project Scope

## Mục tiêu

Xây dựng một hệ thống e-commerce có khả năng mở rộng, dễ bảo trì và thể hiện được các năng lực backend/microservices quan trọng:

- API Gateway làm entry point.
- Authentication/authorization bằng JWT.
- Product catalog có cache và search.
- Cart lưu trong Redis.
- Order processing theo hướng event-driven.
- Inventory reservation để tránh oversell.
- Payment service hỗ trợ mock payment, có thể mở rộng sang Stripe/VNPay.
- Notification service xử lý email/SMS bất đồng bộ.
- Monitoring, logging, tracing và health checks.
- Docker Compose để chạy local toàn bộ hệ thống.
- CI/CD cơ bản để build, test và lint.

## In scope

- Backend microservices bằng Java/Spring Boot.
- REST APIs cho user, product, cart, order, payment.
- Kafka event flow cho order/payment/inventory/notification.
- PostgreSQL cho persistent data.
- Redis cho cart, cache và rate limiting.
- Elasticsearch/OpenSearch cho product search, nếu còn thời gian sau MVP.
- Prometheus/Grafana hoặc Actuator metrics tối thiểu.
- Test coverage cho service layer và integration flow quan trọng.

## Out of scope cho MVP

- Frontend production-grade.
- Kubernetes production deployment.
- Real payment gateway bắt buộc.
- Multi-tenant marketplace phức tạp.
- Recommendation engine.
- Warehouse/shipping integration thực tế.

Các phần này có thể đưa vào phase mở rộng sau khi backend core ổn định.

## Success criteria

Hệ thống được xem là đạt yêu cầu khi:

- Chạy local bằng một lệnh `docker compose up --build`.
- API Gateway route được đến các service nội bộ.
- JWT được validate tại gateway hoặc từng service theo cấu hình.
- Checkout flow chạy end-to-end từ cart đến order paid/cancelled.
- Inventory không bị trừ âm trong case checkout đồng thời.
- Payment event được xử lý idempotent.
- Consumer retry lỗi tạm thời và đẩy lỗi không xử lý được vào DLQ.
- Có log request correlation id hoặc trace id xuyên service.
- Có README hướng dẫn chạy và test.

