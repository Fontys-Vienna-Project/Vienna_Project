package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;

import java.util.Optional;

/** Input port: load a stored plan, so the review page still shows it after a reload. */
public interface GetOptimizationPlanUseCase {

    /** The most recently calculated plan, whatever its status. Empty if no plan was calculated yet. */
    Optional<OptimizationPlan> findLatest();
}