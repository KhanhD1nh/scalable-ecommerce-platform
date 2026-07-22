package com.khanhd1nh.order.application.query;

import com.khanhd1nh.order.domain.model.Order;
import com.khanhd1nh.order.domain.port.in.query.GetOrderByIdQuery;
import com.khanhd1nh.order.domain.port.out.OrderPersistencePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GetOrderByIdQueryHandler implements GetOrderByIdQuery {

    private final OrderPersistencePort persistencePort;

    public GetOrderByIdQueryHandler(OrderPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Override
    public OrderView getOrderById(UUID orderId) {
        Order order = persistencePort.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        return toView(order);
    }

    static OrderView toView(Order order) {
        var items = order.getItems().stream()
                .map(i -> new OrderView.OrderItemView(
                        i.getId(), i.getProductId(), i.getProductNameSnapshot(),
                        i.getUnitPrice(), i.getQuantity(), i.getLineTotal()))
                .toList();
        return new OrderView(
                order.getId(), order.getUserId(), order.getStatus().name(),
                order.getTotalAmount(), order.getCurrency(),
                items, order.getCreatedAt(), order.getUpdatedAt());
    }
}
