package com.khanhd1nh.order.domain.port.in.query;

import com.khanhd1nh.order.application.query.OrderView;

import java.util.UUID;

public interface GetOrderByIdQuery {
    OrderView getOrderById(UUID orderId);
}
