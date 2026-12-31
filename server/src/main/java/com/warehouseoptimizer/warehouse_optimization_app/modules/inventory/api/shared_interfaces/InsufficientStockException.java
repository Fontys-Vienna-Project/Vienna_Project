package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_interfaces;

/** Thrown when fewer units are available than should be reserved. Nothing is reserved then. */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(Long productId, Long warehouseId, int quantity) {
        super("Warehouse " + warehouseId + " no longer has " + quantity + " units of product " + productId + ".");
    }
}