package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions;

/** Thrown when a plan can no longer be carried out, because orders or stock changed since it was calculated. */
public class PlanOutdatedException extends RuntimeException {

    public PlanOutdatedException(String reason) {
        super(reason + " Please recalculate the plan.");
    }
}