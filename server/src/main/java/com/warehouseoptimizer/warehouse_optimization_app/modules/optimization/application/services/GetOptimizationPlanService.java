package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in.GetOptimizationPlanUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.OptimizationPlanRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GetOptimizationPlanService implements GetOptimizationPlanUseCase {

    private final OptimizationPlanRepository plans;

    public GetOptimizationPlanService(OptimizationPlanRepository plans) {
        this.plans = plans;
    }

    @Override
    public Optional<OptimizationPlan> findLatest() {
        return plans.findLatest();
    }
}