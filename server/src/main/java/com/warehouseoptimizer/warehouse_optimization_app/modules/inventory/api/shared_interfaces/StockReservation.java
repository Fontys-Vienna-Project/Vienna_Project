package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_interfaces;

/**
 * Public backend contract: reserve stock for an order that a warehouse will supply.
 * Reserved units stay on hand until they are shipped, but are no longer available for other orders.
 */
public interface StockReservation {

    /** Reserves the quantity, or throws InsufficientStockException and reserves nothing. */
    void reserve(Long productId, Long warehouseId, int quantity);
}