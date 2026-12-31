package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.in;

/** Input port: reserve units of a product in a warehouse. */
public interface ReserveStockUseCase {

    /** Reserves the quantity, or throws InsufficientStockException and reserves nothing. */
    void reserve(Long productId, Long warehouseId, int quantity);
}