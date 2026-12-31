package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions;

/** Thrown when a plan with the given id does not exist. */
public class PlanNotFoundException extends RuntimeException {

    public PlanNotFoundException(Long planId) {
        super("Plan " + planId + " does not exist.");
    }
}