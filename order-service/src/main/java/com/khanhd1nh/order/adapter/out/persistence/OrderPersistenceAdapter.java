package com.khanhd1nh.order.adapter.out.persistence;

import com.khanhd1nh.order.adapter.out.persistence.entity.OrderJpaEntity;
import com.khanhd1nh.order.adapter.out.persistence.entity.OrderOutboxJpaEntity;
import com.khanhd1nh.order.adapter.out.persistence.repository.OrderJpaRepository;
import com.khanhd1nh.order.adapter.out.persistence.repository.OrderOutboxJpaRepository;
import com.khanhd1nh.order.domain.model.Order;
import com.khanhd1nh.order.domain.port.out.OrderPersistencePort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Persistence Adapter — implements the domain's OrderPersistencePort.
 * This is the ONLY class that knows about JPA / Spring Data.
 * Domain layer never imports this class directly.
 */
@Component
public class OrderPersistenceAdapter implements OrderPersistencePort {

    private final OrderJpaRepository orderJpaRepository;
    private final OrderOutboxJpaRepository outboxJpaRepository;
    private final OrderMapper mapper;

    public OrderPersistenceAdapter(OrderJpaRepository orderJpaRepository,
                                   OrderOutboxJpaRepository outboxJpaRepository,
                                   OrderMapper mapper) {
        this.orderJpaRepository = orderJpaRepository;
        this.outboxJpaRepository = outboxJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Order> findById(UUID orderId) {
        return orderJpaRepository.findById(orderId).map(mapper::toDomain);
    }

    @Override
    public Optional<Order> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey) {
        return orderJpaRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey)
                .map(mapper::toDomain);
    }

    @Override
    public Page<Order> findByUserId(UUID userId, Pageable pageable) {
        return orderJpaRepository.findByUserId(userId, pageable).map(mapper::toDomain);
    }

    @Override
    public Order save(Order order) {
        OrderJpaEntity entity = mapper.toEntity(order);
        // Merge existing items to avoid orphan issues
        orderJpaRepository.findById(order.getId()).ifPresent(existing -> {
            entity.getItems().forEach(i -> i.setOrder(entity));
        });
        entity.getItems().forEach(i -> i.setOrder(entity));
        return mapper.toDomain(orderJpaRepository.save(entity));
    }

    @Override
    public void saveOutboxEvent(UUID orderId, String eventType, String payloadJson) {
        OrderOutboxJpaEntity outbox = new OrderOutboxJpaEntity(
                UUID.randomUUID(), orderId, eventType, payloadJson);
        outboxJpaRepository.save(outbox);
    }
}
