package com.khanhd1nh.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.khanhd1nh.order.domain.Order;
import com.khanhd1nh.order.domain.OrderOutboxEvent;
import com.khanhd1nh.order.dto.CreateOrderItemRequest;
import com.khanhd1nh.order.dto.CreateOrderRequest;
import com.khanhd1nh.order.repository.OrderOutboxRepository;
import com.khanhd1nh.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderOutboxRepository outboxRepository;

    private ObjectMapper objectMapper = new ObjectMapper();
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, outboxRepository, objectMapper);
    }

    @Test
    void createOrder_Success() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        String idempotencyKey = "idemp-key-123";

        CreateOrderRequest request = new CreateOrderRequest(
                idempotencyKey,
                List.of(new CreateOrderItemRequest(productId, "Keyboard", new BigDecimal("100.00"), 2))
        );

        when(orderRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey)).thenReturn(Optional.empty());
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order order = orderService.createOrder(userId, request);

        assertThat(order).isNotNull();
        assertThat(order.getUserId()).isEqualTo(userId);
        assertThat(order.getTotalAmount()).isEqualTo(new BigDecimal("200.00"));
        assertThat(order.getStatus()).isEqualTo("PENDING");
        verify(outboxRepository).save(any(OrderOutboxEvent.class));
    }

    @Test
    void createOrder_DuplicateIdempotencyKey_ReturnsExistingOrder() {
        UUID userId = UUID.randomUUID();
        String idempotencyKey = "idemp-key-123";
        Order existingOrder = new Order(UUID.randomUUID(), userId, new BigDecimal("200.00"), idempotencyKey);

        CreateOrderRequest request = new CreateOrderRequest(
                idempotencyKey,
                List.of(new CreateOrderItemRequest(UUID.randomUUID(), "Keyboard", new BigDecimal("100.00"), 2))
        );

        when(orderRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey)).thenReturn(Optional.of(existingOrder));

        Order order = orderService.createOrder(userId, request);

        assertThat(order).isSameAs(existingOrder);
    }
}
