package com.khanhd1nh.order.domain.port.in.command;

import com.khanhd1nh.order.domain.model.Order;

public interface CancelOrderUseCase {
    Order cancelOrder(java.util.UUID orderId);
}
