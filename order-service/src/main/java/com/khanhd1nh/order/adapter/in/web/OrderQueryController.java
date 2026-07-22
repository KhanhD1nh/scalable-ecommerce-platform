package com.khanhd1nh.order.adapter.in.web;

import com.khanhd1nh.order.application.query.OrderView;
import com.khanhd1nh.order.domain.port.in.query.GetOrderByIdQuery;
import com.khanhd1nh.order.domain.port.in.query.GetUserOrdersQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Query Controller — handles only read operations (GET).
 * Uses readOnly transaction path through query handlers.
 * Returns OrderView projections, NOT domain objects.
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderQueryController {

    private final GetOrderByIdQuery getOrderByIdQuery;
    private final GetUserOrdersQuery getUserOrdersQuery;

    public OrderQueryController(GetOrderByIdQuery getOrderByIdQuery,
                                GetUserOrdersQuery getUserOrdersQuery) {
        this.getOrderByIdQuery = getOrderByIdQuery;
        this.getUserOrdersQuery = getUserOrdersQuery;
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderView> getOrderById(@PathVariable UUID orderId) {
        return ResponseEntity.ok(getOrderByIdQuery.getOrderById(orderId));
    }

    @GetMapping
    public ResponseEntity<Page<OrderView>> getUserOrders(
            @RequestHeader("X-User-Id") UUID userId,
            Pageable pageable) {
        return ResponseEntity.ok(getUserOrdersQuery.getUserOrders(userId, pageable));
    }
}
