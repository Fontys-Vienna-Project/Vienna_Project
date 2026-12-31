package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.out;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.InventoryItem;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository {

    Optional<InventoryItem> findByProductIdAndWarehouseId(
            Long productId, Long warehouseId);

    List<InventoryItem> findByWarehouseId(Long warehouseId);

    /** Reserves the quantity if enough units are available. Returns false and changes nothing otherwise. */
    boolean reserve(Long productId, Long warehouseId, int quantity);
}