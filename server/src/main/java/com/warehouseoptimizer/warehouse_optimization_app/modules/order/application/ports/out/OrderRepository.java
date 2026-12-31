package com.warehouseoptimizer.warehouse_optimization_app.modules.order.application.ports.out;

import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.Order;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrderStatus;

import java.util.Collection;
import java.util.List;

public interface OrderRepository {

    List<Order> findByStatus(OrderStatus status);

    /**
     * Changes the status of the given orders, but only of those that currently have currentStatus.
     *
     * @return how many orders were changed
     */
    int changeStatus(Collection<Long> orderIds, OrderStatus currentStatus, OrderStatus newStatus);
}