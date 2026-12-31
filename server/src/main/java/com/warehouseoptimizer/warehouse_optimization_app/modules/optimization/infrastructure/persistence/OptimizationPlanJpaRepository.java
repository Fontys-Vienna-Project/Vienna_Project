package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.persistence;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.PlanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

interface OptimizationPlanJpaRepository extends JpaRepository<OptimizationPlanEntity, Long> {

    /** The newest plan; the id decides if two plans were created in the same moment. */
    Optional<OptimizationPlanEntity> findFirstByOrderByCreatedAtDescIdDesc();

    /**
     * Changes the status of all plans with the given status in one UPDATE.
     * Runs at once, so the old pending plan is gone before a new one is inserted.
     */
    @Modifying
    @Query("UPDATE OptimizationPlanEntity p SET p.status = :newStatus WHERE p.status = :currentStatus")
    int changeStatus(@Param("currentStatus") PlanStatus currentStatus,
                     @Param("newStatus") PlanStatus newStatus);

    /**
     * Records a decision in one UPDATE, only if the plan still has currentStatus.
     * If two people decide at the same time, only one of them changes the row.
     * clearAutomatically: plans loaded before are reloaded afterwards, with the new status.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE OptimizationPlanEntity p SET p.status = :newStatus, p.decidedBy = :decidedBy, "
            + "p.decidedAt = :decidedAt, p.rejectReason = :rejectReason "
            + "WHERE p.id = :planId AND p.status = :currentStatus")
    int decide(@Param("planId") Long planId,
               @Param("currentStatus") PlanStatus currentStatus,
               @Param("newStatus") PlanStatus newStatus,
               @Param("decidedBy") String decidedBy,
               @Param("decidedAt") LocalDateTime decidedAt,
               @Param("rejectReason") String rejectReason);
}