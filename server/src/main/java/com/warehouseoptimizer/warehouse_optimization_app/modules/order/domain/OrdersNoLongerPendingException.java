package com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain;

/** Thrown when orders should start processing, but some of them are not pending any more. */
public class OrdersNoLongerPendingException extends RuntimeException {

    public OrdersNoLongerPendingException(int count) {
        super(count == 1
                ? "One of the orders is no longer pending."
                : count + " of the orders are no longer pending.");
    }
}