package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.infrastructure.integration;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_interfaces.StockReservation;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.in.ReserveStockUseCase;
import org.springframework.stereotype.Component;

/** Offers the reservation to other modules through the public api, like InventoryAvailabilityAdapter. */
@Component
public class StockReservationAdapter implements StockReservation {

    private final ReserveStockUseCase reserveStockUseCase;

    public StockReservationAdapter(ReserveStockUseCase reserveStockUseCase) {
        this.reserveStockUseCase = reserveStockUseCase;
    }

    @Override
    public void reserve(Long productId, Long warehouseId, int quantity) {
        reserveStockUseCase.reserve(productId, warehouseId, quantity);
    }
}