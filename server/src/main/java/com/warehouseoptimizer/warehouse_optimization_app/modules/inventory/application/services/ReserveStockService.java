package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_interfaces.InsufficientStockException;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.in.ReserveStockUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.out.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReserveStockService implements ReserveStockUseCase {

    private final InventoryRepository repository;

    public ReserveStockService(InventoryRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void reserve(Long productId, Long warehouseId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to reserve must be greater than 0");
        }
        if (!repository.reserve(productId, warehouseId, quantity)) {
            throw new InsufficientStockException(productId, warehouseId, quantity);
        }
    }
}