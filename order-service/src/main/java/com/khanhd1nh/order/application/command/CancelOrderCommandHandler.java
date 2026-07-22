package com.khanhd1nh.order.application.command;

import com.khanhd1nh.order.domain.model.Order;
import com.khanhd1nh.order.domain.port.in.command.CancelOrderUseCase;
import com.khanhd1nh.order.domain.port.out.OrderPersistencePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class CancelOrderCommandHandler implements CancelOrderUseCase {

    private final OrderPersistencePort persistencePort;

    public CancelOrderCommandHandler(OrderPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Override
    public Order cancelOrder(UUID orderId) {
        Order order = persistencePort.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        order.cancel(); // business rule enforced in domain
        return persistencePort.save(order);
    }
}
