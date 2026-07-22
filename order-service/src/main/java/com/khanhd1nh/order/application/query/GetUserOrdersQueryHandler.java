package com.khanhd1nh.order.application.query;

import com.khanhd1nh.order.domain.port.in.query.GetUserOrdersQuery;
import com.khanhd1nh.order.domain.port.out.OrderPersistencePort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GetUserOrdersQueryHandler implements GetUserOrdersQuery {

    private final OrderPersistencePort persistencePort;

    public GetUserOrdersQueryHandler(OrderPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Override
    public Page<OrderView> getUserOrders(UUID userId, Pageable pageable) {
        return persistencePort.findByUserId(userId, pageable)
                .map(GetOrderByIdQueryHandler::toView);
    }
}
