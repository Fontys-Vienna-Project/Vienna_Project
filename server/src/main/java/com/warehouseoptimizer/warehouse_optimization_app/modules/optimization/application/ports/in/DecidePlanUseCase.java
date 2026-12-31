package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;

/** Input port: a manager accepts or rejects a pending plan. */
public interface DecidePlanUseCase {

    /** Reserves the stock, starts processing the orders and marks the plan as accepted. All or nothing. */
    OptimizationPlan accept(Long planId, String decidedBy);

    /** Marks the plan as rejected with a reason. The orders stay pending for the next plan. */
    OptimizationPlan reject(Long planId, String decidedBy, String reason);
}