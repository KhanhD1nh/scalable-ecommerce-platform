package com.khanhd1nh.order.domain.port.in.command;

import com.khanhd1nh.order.domain.model.Order;

public interface CreateOrderUseCase {
    Order createOrder(CreateOrderCommand command);
}
