package com.warehouseoptimizer.warehouse_optimization_app.modules.order.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.order.application.ports.in.StartOrderProcessingUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.application.ports.out.OrderRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrderStatus;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrdersNoLongerPendingException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Set;

@Service
public class StartOrderProcessingService implements StartOrderProcessingUseCase {

    private final OrderRepository orderRepository;

    public StartOrderProcessingService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public void startProcessing(Collection<Long> orderIds) {
        Set<Long> ids = Set.copyOf(orderIds);
        int changed = orderRepository.changeStatus(ids, OrderStatus.PENDING, OrderStatus.PROCESSING);

        if (changed != ids.size()) {
            // Throwing rolls the transaction back, so none of the orders change
            throw new OrdersNoLongerPendingException(ids.size() - changed);
        }
    }
}