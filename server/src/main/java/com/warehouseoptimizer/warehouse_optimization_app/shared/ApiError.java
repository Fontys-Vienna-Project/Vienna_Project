package com.warehouseoptimizer.warehouse_optimization_app.shared;

/**
 * Body of every error response: {"message": "..."}.
 * The message is meant for the user, so the frontend can show it as it is.
 */
public record ApiError(String message) {
}