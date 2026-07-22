package com.khanhd1nh.order.application.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.khanhd1nh.common.event.EventEnvelope;
import com.khanhd1nh.order.domain.model.Order;
import com.khanhd1nh.order.domain.model.OrderItem;
import com.khanhd1nh.order.domain.port.in.command.CreateOrderCommand;
import com.khanhd1nh.order.domain.port.in.command.CreateOrderUseCase;
import com.khanhd1nh.order.domain.port.out.OrderPersistencePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CreateOrderCommandHandler implements CreateOrderUseCase {

    private final OrderPersistencePort persistencePort;
    private final ObjectMapper objectMapper;

    public CreateOrderCommandHandler(OrderPersistencePort persistencePort,
                                     ObjectMapper objectMapper) {
        this.persistencePort = persistencePort;
        this.objectMapper = objectMapper.findAndRegisterModules();
    }

    @Override
    public Order createOrder(CreateOrderCommand command) {
        // Idempotency check
        persistencePort.findByUserIdAndIdempotencyKey(command.userId(), command.idempotencyKey())
                .ifPresent(existing -> {
                    throw new DuplicateOrderException(existing.getId());
                });

        // Map command items → domain items
        List<OrderItem> items = command.items().stream()
                .map(i -> new OrderItem(
                        UUID.randomUUID(),
                        i.productId(),
                        i.productNameSnapshot(),
                        i.unitPrice(),
                        i.quantity()))
                .toList();

        // Create aggregate via factory method (business logic inside domain)
        Order order = Order.create(command.userId(), items, command.idempotencyKey());

        // Persist aggregate
        Order saved = persistencePort.save(order);

        // Transactional Outbox — same DB transaction as the order save
        saveOutboxEvent(saved);

        return saved;
    }

    private void saveOutboxEvent(Order order) {
        try {
            EventEnvelope<Object> envelope = EventEnvelope.create(
                    "OrderCreatedEvent",
                    order.getId().toString(),
                    "order-service",
                    null,
                    order);
            String json = objectMapper.writeValueAsString(envelope);
            persistencePort.saveOutboxEvent(order.getId(), "OrderCreatedEvent", json);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize outbox event", e);
        }
    }
}
