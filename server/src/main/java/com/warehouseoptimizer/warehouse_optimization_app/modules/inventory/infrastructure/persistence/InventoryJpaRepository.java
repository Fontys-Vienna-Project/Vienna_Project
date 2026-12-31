package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

interface InventoryJpaRepository extends JpaRepository<InventoryItemEntity, Long> {

    Optional<InventoryItemEntity> findByProductIdAndWarehouseId(
            Long productId, Long warehouseId);

    List<InventoryItemEntity> findByWarehouseId(Long warehouseId);

    /** Checks and reserves in one UPDATE, so nobody can take the same units in between. */
    @Modifying
    @Query("UPDATE InventoryItemEntity i SET i.reserved = i.reserved + :quantity "
            + "WHERE i.productId = :productId AND i.warehouseId = :warehouseId "
            + "AND i.onHand - i.reserved >= :quantity")
    int reserve(@Param("productId") Long productId,
                @Param("warehouseId") Long warehouseId,
                @Param("quantity") int quantity);
}