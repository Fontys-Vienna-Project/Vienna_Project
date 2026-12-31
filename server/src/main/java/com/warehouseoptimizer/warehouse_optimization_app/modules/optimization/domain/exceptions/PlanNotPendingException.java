package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.PlanStatus;

/** Thrown when someone decides on a plan that was already decided on or replaced. */
public class PlanNotPendingException extends RuntimeException {

    /** @param status the current status, or null if it changed while deciding */
    public PlanNotPendingException(Long planId, PlanStatus status) {
        super(status == null
                ? "Plan " + planId + " is no longer pending. Please reload the page."
                : "Plan " + planId + " is " + status.name().toLowerCase() + " and can no longer be changed.");
    }
}