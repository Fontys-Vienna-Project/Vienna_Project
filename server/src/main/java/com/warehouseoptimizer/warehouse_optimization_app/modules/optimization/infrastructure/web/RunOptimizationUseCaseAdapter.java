package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web;

import com.warehouseoptimizer.warehouse_optimization_app.shared.ApiError;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in.RunOptimizationUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.NoPendingOrdersException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/optimization")
public class RunOptimizationUseCaseAdapter {

    private final RunOptimizationUseCase runOptimizationUseCase;

    public RunOptimizationUseCaseAdapter(RunOptimizationUseCase runOptimizationUseCase) {
        this.runOptimizationUseCase = runOptimizationUseCase;
    }

    /** Calculates and stores a plan for all orders that currently wait for a warehouse. */
    @PostMapping("/plan")
    public OptimizationPlan createPlan(Principal principal) {
        // Only admins and managers get here (WebSecurityConfig), so there is always a logged-in user
        return runOptimizationUseCase.createPlan(principal.getName());
    }

    @ExceptionHandler(NoPendingOrdersException.class)
    public ResponseEntity<ApiError> handleNoPendingOrders(NoPendingOrdersException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(ex.getMessage()));
    }
}