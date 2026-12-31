package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.persistence;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan.PlannedAssignment;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan.PlannedUnmet;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.OptimizationPlanRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.PlanStatus;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
@Transactional
public class OptimizationPlanRepositoryAdapter implements OptimizationPlanRepository {

    private final OptimizationPlanJpaRepository jpaRepository;

    public OptimizationPlanRepositoryAdapter(OptimizationPlanJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public OptimizationPlan save(OptimizationPlan plan) {
        OptimizationPlanEntity entity = new OptimizationPlanEntity(
                plan.runId(),
                plan.strategy(),
                plan.status(),
                money(plan.baselineCost()),
                money(plan.optimizedCost()),
                rate(plan.costPerKm()),
                rate(plan.costPerTonneKm()),
                plan.createdAt(),
                plan.createdBy());

        plan.assignments().forEach(assignment -> entity.addAssignment(new OptimizationPlanAssignmentEntity(
                assignment.orderId(),
                assignment.storeName(),
                assignment.warehouseId(),
                assignment.warehouseName(),
                measure(assignment.distanceKm()),
                measure(assignment.weightKg()),
                money(assignment.distanceCost()),
                money(assignment.weightCost()),
                money(assignment.transportCost()))));

        plan.unmetOrders().forEach(unmet -> entity.addUnmetOrder(new OptimizationPlanUnmetEntity(
                unmet.orderId(), unmet.storeName(), unmet.reason())));

        return toDomain(jpaRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OptimizationPlan> findLatest() {
        return jpaRepository.findFirstByOrderByCreatedAtDescIdDesc().map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OptimizationPlan> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public void supersedePending() {
        jpaRepository.changeStatus(PlanStatus.PENDING, PlanStatus.SUPERSEDED);
    }

    @Override
    public boolean markDecided(Long planId,
                               PlanStatus newStatus,
                               String decidedBy,
                               LocalDateTime decidedAt,
                               String rejectReason) {
        return jpaRepository.decide(
                planId, PlanStatus.PENDING, newStatus, decidedBy, decidedAt, rejectReason) == 1;
    }

    private OptimizationPlan toDomain(OptimizationPlanEntity entity) {
        return new OptimizationPlan(
                entity.getId(),
                entity.getRunId(),
                entity.getStrategy(),
                entity.getStatus(),
                entity.getBaselineCost().doubleValue(),
                entity.getOptimizedCost().doubleValue(),
                entity.getCostPerKm().doubleValue(),
                entity.getCostPerTonneKm().doubleValue(),
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getDecidedAt(),
                entity.getDecidedBy(),
                entity.getRejectReason(),
                entity.getAssignments().stream()
                        .map(assignment -> new PlannedAssignment(
                                assignment.getOrderId(),
                                assignment.getStoreName(),
                                assignment.getWarehouseId(),
                                assignment.getWarehouseName(),
                                assignment.getDistanceKm().doubleValue(),
                                assignment.getWeightKg().doubleValue(),
                                assignment.getDistanceCost().doubleValue(),
                                assignment.getWeightCost().doubleValue(),
                                assignment.getTransportCost().doubleValue()))
                        .toList(),
                entity.getUnmetOrders().stream()
                        .map(unmet -> new PlannedUnmet(unmet.getOrderId(), unmet.getStoreName(), unmet.getReason()))
                        .toList());
    }

    /** Euros, rounded to cents like the NUMERIC(12, 2) columns. */
    private static BigDecimal money(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }

    /** Prices per km or tonne-km, with four decimals like the NUMERIC(10, 4) columns. */
    private static BigDecimal rate(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP);
    }

    /** Kilometres and kilograms, with two decimals like the NUMERIC(10, 2) columns. */
    private static BigDecimal measure(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}