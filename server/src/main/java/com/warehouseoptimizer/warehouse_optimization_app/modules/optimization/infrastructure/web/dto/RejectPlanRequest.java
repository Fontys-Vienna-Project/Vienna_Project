package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web.dto;

/** Body of POST /api/optimization/plans/{planId}/reject. */
public record RejectPlanRequest(String reason) {
}