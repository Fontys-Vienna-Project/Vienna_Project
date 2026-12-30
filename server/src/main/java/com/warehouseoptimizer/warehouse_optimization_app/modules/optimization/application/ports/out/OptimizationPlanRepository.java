package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;

import java.util.Optional;

/** Output port: where calculated plans are stored, so they survive a page reload. */
public interface OptimizationPlanRepository {

    /** Stores a new plan and returns it with its database id. */
    OptimizationPlan save(OptimizationPlan plan);

    /** The most recently created plan, whatever its status. */
    Optional<OptimizationPlan> findLatest();

    Optional<OptimizationPlan> findById(Long id);

    /** Marks the plan that still waits for a decision as SUPERSEDED, if there is one. */
    void supersedePending();
}