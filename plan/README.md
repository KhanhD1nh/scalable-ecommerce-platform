# Scalable E-Commerce Platform - Project Documentation

Tài liệu này tổng hợp kế hoạch triển khai dự án theo đề bài:

https://roadmap.sh/projects/scalable-ecommerce-platform

Mục tiêu là xây dựng một nền tảng e-commerce có khả năng mở rộng bằng Java, Spring Boot, microservices, Docker, message broker, caching, observability và CI/CD.

## Cấu trúc tài liệu

- [01-project-scope.md](./01-project-scope.md): Phạm vi, mục tiêu, non-goals và tiêu chí hoàn thành.
- [02-architecture.md](./02-architecture.md): Kiến trúc hệ thống, service boundaries và tech stack.
- [03-api-contracts.md](./03-api-contracts.md): API contract tối thiểu cho từng service.
- [04-data-model.md](./04-data-model.md): Entity/schema chính và ownership dữ liệu.
- [05-workflows.md](./05-workflows.md): Luồng nghiệp vụ, Saga, payment, inventory và notification.
- [06-implementation-roadmap.md](./06-implementation-roadmap.md): Roadmap triển khai theo phase.
- [07-verification-plan.md](./07-verification-plan.md): Kế hoạch test, checklist nghiệm thu và demo flow.
- [08-test-strategy.md](./08-test-strategy.md): Chiến lược unit test, integration test, API automation test và CI.

## Quyết định nền tảng

- Repository: monorepo, Maven multi-module.
- Maven Group ID: `com.khanhd1nh`
- Language: Java 21 LTS.
- Framework: Spring Boot 3.x, Spring Cloud.
- Local runtime: Docker Compose.
- Service style: microservices backend-first.
- Database strategy: database per service, có thể triển khai local bằng nhiều database/schema trong cùng PostgreSQL instance.
- Communication:
  - Synchronous: REST qua API Gateway và service-to-service client.
  - Asynchronous: Kafka events cho order/payment/inventory/notification.

## MVP bắt buộc

MVP được xem là hoàn thành khi chạy được toàn bộ flow sau bằng `docker compose up --build`:

1. Đăng ký và đăng nhập user.
2. Lấy JWT token.
3. Tạo và tìm kiếm product.
4. Thêm product vào cart.
5. Checkout cart để tạo order.
6. Reserve inventory.
7. Xử lý payment mock.
8. Cập nhật order status.
9. Gửi notification bất đồng bộ.
10. Có log, health check và metric cơ bản.
