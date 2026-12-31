package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;

/** Input port: calculate and store a plan for all orders that currently wait for a warehouse. */
public interface RunOptimizationUseCase {

    /**
     * Calculates a new plan and stores it as pending.
     * A plan that was still pending is replaced, so nobody can accept an outdated one.
     *
     * @param requestedBy username of the person who started the calculation
     */
    OptimizationPlan createPlan(String requestedBy);
}