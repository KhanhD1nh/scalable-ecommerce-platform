package com.khanhd1nh.order.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.khanhd1nh.common.event.EventEnvelope;
import com.khanhd1nh.order.domain.Order;
import com.khanhd1nh.order.domain.OrderItem;
import com.khanhd1nh.order.domain.OrderOutboxEvent;
import com.khanhd1nh.order.dto.CreateOrderItemRequest;
import com.khanhd1nh.order.dto.CreateOrderRequest;
import com.khanhd1nh.order.repository.OrderOutboxRepository;
import com.khanhd1nh.order.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public OrderService(OrderRepository orderRepository, OrderOutboxRepository outboxRepository, ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper.findAndRegisterModules();
    }

    @Transactional
    public Order createOrder(UUID userId, CreateOrderRequest request) {
        // Enforce idempotency: return existing order if same (userId, idempotencyKey)
        Optional<Order> existingOrder = orderRepository.findByUserIdAndIdempotencyKey(userId, request.getIdempotencyKey());
        if (existingOrder.isPresent()) {
            return existingOrder.get();
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        Order order = new Order(UUID.randomUUID(), userId, BigDecimal.ZERO, request.getIdempotencyKey());

        for (CreateOrderItemRequest itemReq : request.getItems()) {
            OrderItem item = new OrderItem(
                    UUID.randomUUID(),
                    order,
                    itemReq.getProductId(),
                    itemReq.getProductNameSnapshot(),
                    itemReq.getUnitPrice(),
                    itemReq.getQuantity()
            );
            totalAmount = totalAmount.add(item.getLineTotal());
            order.getItems().add(item);
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        // Transactional Outbox Pattern: Save OrderCreatedEvent into Outbox in same DB transaction
        saveOutboxEvent(savedOrder.getId(), "OrderCreatedEvent", savedOrder);

        return savedOrder;
    }

    public Order getOrderById(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
    }

    public Page<Order> getUserOrders(UUID userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable);
    }

    @Transactional
    public Order updateOrderStatus(UUID orderId, String status) {
        Order order = getOrderById(orderId);
        order.setStatus(status);
        return orderRepository.save(order);
    }

    private void saveOutboxEvent(UUID orderId, String eventType, Object payload) {
        try {
            EventEnvelope<Object> envelope = EventEnvelope.create(
                    eventType,
                    orderId.toString(),
                    "order-service",
                    null,
                    payload
            );
            String payloadJson = objectMapper.writeValueAsString(envelope);

            OrderOutboxEvent outbox = new OrderOutboxEvent(
                    UUID.randomUUID(),
                    orderId,
                    eventType,
                    payloadJson
            );
            outboxRepository.save(outbox);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize outbox event payload", e);
        }
    }
}
