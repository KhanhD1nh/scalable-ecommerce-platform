package com.khanhd1nh.order.adapter.out.persistence;

import com.khanhd1nh.order.adapter.out.persistence.entity.OrderItemJpaEntity;
import com.khanhd1nh.order.adapter.out.persistence.entity.OrderJpaEntity;
import com.khanhd1nh.order.domain.model.Order;
import com.khanhd1nh.order.domain.model.OrderItem;
import com.khanhd1nh.order.domain.model.OrderStatus;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Bidirectional mapper between JPA entities (adapter) and domain objects (domain).
 * This is the anti-corruption layer between persistence and domain.
 */
@Component
public class OrderMapper {

    public Order toDomain(OrderJpaEntity entity) {
        List<OrderItem> items = entity.getItems().stream()
                .map(this::itemToDomain)
                .toList();
        return Order.reconstitute(
                entity.getId(),
                entity.getUserId(),
                OrderStatus.valueOf(entity.getStatus()),
                entity.getTotalAmount(),
                entity.getCurrency(),
                entity.getIdempotencyKey(),
                items,
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    public OrderJpaEntity toEntity(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.setId(order.getId());
        entity.setUserId(order.getUserId());
        entity.setStatus(order.getStatus().name());
        entity.setTotalAmount(order.getTotalAmount());
        entity.setCurrency(order.getCurrency());
        entity.setIdempotencyKey(order.getIdempotencyKey());
        entity.setCreatedAt(order.getCreatedAt());
        entity.setUpdatedAt(order.getUpdatedAt());

        List<OrderItemJpaEntity> itemEntities = order.getItems().stream()
                .map(i -> itemToEntity(i, entity))
                .toList();
        entity.setItems(itemEntities);
        return entity;
    }

    private OrderItem itemToDomain(OrderItemJpaEntity entity) {
        return new OrderItem(
                entity.getId(),
                entity.getProductId(),
                entity.getProductNameSnapshot(),
                entity.getUnitPrice(),
                entity.getQuantity());
    }

    private OrderItemJpaEntity itemToEntity(OrderItem item, OrderJpaEntity orderEntity) {
        OrderItemJpaEntity entity = new OrderItemJpaEntity();
        entity.setId(item.getId());
        entity.setOrder(orderEntity);
        entity.setProductId(item.getProductId());
        entity.setProductNameSnapshot(item.getProductNameSnapshot());
        entity.setUnitPrice(item.getUnitPrice());
        entity.setQuantity(item.getQuantity());
        entity.setLineTotal(item.getLineTotal());
        return entity;
    }
}
