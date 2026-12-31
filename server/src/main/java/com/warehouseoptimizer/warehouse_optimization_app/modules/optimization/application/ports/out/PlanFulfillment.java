package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Output port: what the other modules do when a plan is accepted. */
public interface PlanFulfillment {

    /** The products of the given orders that are still pending. Orders that are not pending any more are missing. */
    Map<Long, List<OrderedProduct>> pendingOrderProducts(Collection<Long> orderIds);

    /** Reserves stock, or throws PlanOutdatedException if the warehouse no longer has enough. */
    void reserveStock(Long productId, Long warehouseId, int quantity);

    /** Moves the orders to processing, or throws PlanOutdatedException if one is not pending any more. */
    void startProcessing(Collection<Long> orderIds);

    /** One product of an order and how many units are ordered. */
    record OrderedProduct(Long productId, int quantity) {
    }
}