package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in.GetOptimizationPlanUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/optimization")
public class GetOptimizationPlanUseCaseAdapter {

    private final GetOptimizationPlanUseCase getOptimizationPlanUseCase;

    public GetOptimizationPlanUseCaseAdapter(GetOptimizationPlanUseCase getOptimizationPlanUseCase) {
        this.getOptimizationPlanUseCase = getOptimizationPlanUseCase;
    }

    /** The newest plan, so the review page still shows it after a reload. 204 if no plan was calculated yet. */
    @GetMapping("/plans/latest")
    public ResponseEntity<OptimizationPlan> latestPlan() {
        return getOptimizationPlanUseCase.findLatest()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}