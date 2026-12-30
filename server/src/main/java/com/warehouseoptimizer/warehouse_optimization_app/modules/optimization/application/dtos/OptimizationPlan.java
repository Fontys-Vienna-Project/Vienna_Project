package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.PlanStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * A calculated plan, with names, ready to be shown on the review page.
 * The id is null until the plan is stored; decidedAt, decidedBy and rejectReason stay null while it is pending.
 */
public record OptimizationPlan(
        Long id,
        String runId,
        String strategy,
        PlanStatus status,
        double baselineCost,
        double optimizedCost,
        double costPerKm,
        double costPerTonneKm,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime decidedAt,
        String decidedBy,
        String rejectReason,
        List<PlannedAssignment> assignments,
        List<PlannedUnmet> unmetOrders) {

    public OptimizationPlan {
        if (status == null) {
            throw new IllegalArgumentException("Plan status is required");
        }
        assignments = List.copyOf(assignments);
        unmetOrders = List.copyOf(unmetOrders);
    }

    public record PlannedAssignment(
            Long orderId,
            String storeName,
            Long warehouseId,
            String warehouseName,
            double distanceKm,
            double weightKg,
            double distanceCost,
            double weightCost,
            double transportCost) {
    }

    public record PlannedUnmet(Long orderId, String storeName, String reason) {
    }
}