package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web;

import com.warehouseoptimizer.warehouse_optimization_app.shared.ApiError;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in.DecidePlanUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.PlanNotFoundException;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.PlanNotPendingException;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.PlanOutdatedException;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web.dto.RejectPlanRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/optimization/plans")
public class DecidePlanUseCaseAdapter {

    private final DecidePlanUseCase decidePlanUseCase;

    public DecidePlanUseCaseAdapter(DecidePlanUseCase decidePlanUseCase) {
        this.decidePlanUseCase = decidePlanUseCase;
    }

    /** Accepts the plan: stock is reserved and the orders start processing. */
    @PostMapping("/{planId}/accept")
    public OptimizationPlan accept(@PathVariable Long planId, Principal principal) {
        return decidePlanUseCase.accept(planId, principal.getName());
    }

    /** Rejects the plan with a reason. The orders stay pending. */
    @PostMapping("/{planId}/reject")
    public OptimizationPlan reject(@PathVariable Long planId,
                                   @RequestBody RejectPlanRequest request,
                                   Principal principal) {
        return decidePlanUseCase.reject(planId, principal.getName(), request.reason());
    }


    @ExceptionHandler(PlanNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(PlanNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(ex.getMessage()));
    }

    @ExceptionHandler({PlanNotPendingException.class, PlanOutdatedException.class})
    public ResponseEntity<ApiError> handleConflict(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(ex.getMessage()));
    }
}