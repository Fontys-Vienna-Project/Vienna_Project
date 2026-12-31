package com.warehouseoptimizer.warehouse_optimization_app.modules.order.infrastructure.persistence;

import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

interface OrderJpaRepository extends JpaRepository<OrderEntity, Long> {

    @EntityGraph(attributePaths = "items")
    List<OrderEntity> findByStatus(OrderStatus status);

    /** One UPDATE: only orders that still have currentStatus are changed. */
    @Modifying
    @Query("UPDATE OrderEntity o SET o.status = :newStatus "
            + "WHERE o.id IN :orderIds AND o.status = :currentStatus")
    int changeStatus(@Param("orderIds") Collection<Long> orderIds,
                     @Param("currentStatus") OrderStatus currentStatus,
                     @Param("newStatus") OrderStatus newStatus);
}