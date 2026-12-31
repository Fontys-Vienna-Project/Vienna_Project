package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions;

/** Thrown when a plan should be calculated, but no order waits for a warehouse. Nothing is stored then. */
public class NoPendingOrdersException extends RuntimeException {

    public NoPendingOrdersException() {
        super("There are no pending orders to plan right now.");
    }
}