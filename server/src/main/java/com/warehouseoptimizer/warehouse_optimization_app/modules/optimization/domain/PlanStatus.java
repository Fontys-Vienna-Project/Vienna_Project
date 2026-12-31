package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain;

/** Where a plan stands in the review. */
public enum PlanStatus {

    /** Calculated, waits for a manager to accept or reject it. Only one plan can be pending. */
    PENDING,

    /** Accepted: the orders are processed and the stock is reserved. */
    ACCEPTED,

    /** Rejected with a reason: the orders stay pending for the next plan. */
    REJECTED,

    /** Replaced by a newer calculation before anyone decided on it. */
    SUPERSEDED
}