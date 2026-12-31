package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.infrastructure.persistence;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.out.InventoryRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.InventoryItem;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class InventoryRepositoryAdapter implements InventoryRepository {

    private final InventoryJpaRepository jpaRepository;

    public InventoryRepositoryAdapter(InventoryJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<InventoryItem> findByProductIdAndWarehouseId(
            Long productId, Long warehouseId) {

        return jpaRepository
                .findByProductIdAndWarehouseId(productId, warehouseId)
                .map(this::toDomain);
    }

    @Override
    public List<InventoryItem> findByWarehouseId(Long warehouseId) {
        return jpaRepository.findByWarehouseId(warehouseId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public boolean reserve(Long productId, Long warehouseId, int quantity) {
        return jpaRepository.reserve(productId, warehouseId, quantity) > 0;
    }

    private InventoryItem toDomain(InventoryItemEntity item) {
        return new InventoryItem(
                item.getProductId(),
                item.getWarehouseId(),
                item.getDemandInUnits(),
                item.getOnHand(),
                item.getReserved()
        );
    }
}