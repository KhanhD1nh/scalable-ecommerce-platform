package com.khanhd1nh.order.domain.port.in.query;

import com.khanhd1nh.order.application.query.OrderView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface GetUserOrdersQuery {
    Page<OrderView> getUserOrders(UUID userId, Pageable pageable);
}
