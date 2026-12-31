package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan.PlannedAssignment;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in.DecidePlanUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.OptimizationPlanRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.PlanFulfillment;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.PlanFulfillment.OrderedProduct;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.PlanStatus;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.PlanNotFoundException;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.PlanNotPendingException;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.PlanOutdatedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class DecidePlanService implements DecidePlanUseCase {

    /** Same as the reject_reason column in V20. */
    static final int MAX_REASON_LENGTH = 500;

    private final OptimizationPlanRepository plans;
    private final PlanFulfillment fulfillment;

    public DecidePlanService(OptimizationPlanRepository plans, PlanFulfillment fulfillment) {
        this.plans = plans;
        this.fulfillment = fulfillment;
    }

    @Override
    @Transactional
    public OptimizationPlan accept(Long planId, String decidedBy) {
        OptimizationPlan plan = requirePending(planId);

        // First claim the plan: if two managers accept at the same time, only one gets past this line
        claim(planId, PlanStatus.ACCEPTED, decidedBy, null);

        List<Long> orderIds = plan.assignments().stream().map(PlannedAssignment::orderId).toList();
        if (!orderIds.isEmpty()) {
            Map<Long, List<OrderedProduct>> productsByOrder = fulfillment.pendingOrderProducts(orderIds);

            for (PlannedAssignment assignment : plan.assignments()) {
                List<OrderedProduct> products = productsByOrder.get(assignment.orderId());
                if (products == null) {
                    throw new PlanOutdatedException("Order #" + assignment.orderId() + " is no longer pending.");
                }
                for (OrderedProduct product : products) {
                    fulfillment.reserveStock(product.productId(), assignment.warehouseId(), product.quantity());
                }
            }

            fulfillment.startProcessing(orderIds);
        }

        // Any exception above rolls everything back, the claim included, so the plan stays pending
        return plans.findById(planId).orElseThrow(() -> new PlanNotFoundException(planId));
    }

    @Override
    @Transactional
    public OptimizationPlan reject(Long planId, String decidedBy, String reason) {
        String trimmedReason = reason == null ? "" : reason.trim();
        if (trimmedReason.isEmpty()) {
            throw new IllegalArgumentException("A reason is required to reject a plan.");
        }
        if (trimmedReason.length() > MAX_REASON_LENGTH) {
            throw new IllegalArgumentException("The reason must not be longer than " + MAX_REASON_LENGTH + " characters.");
        }

        requirePending(planId);
        claim(planId, PlanStatus.REJECTED, decidedBy, trimmedReason);

        return plans.findById(planId).orElseThrow(() -> new PlanNotFoundException(planId));
    }

    private OptimizationPlan requirePending(Long planId) {
        OptimizationPlan plan = plans.findById(planId).orElseThrow(() -> new PlanNotFoundException(planId));
        if (plan.status() != PlanStatus.PENDING) {
            throw new PlanNotPendingException(planId, plan.status());
        }
        return plan;
    }

    private void claim(Long planId, PlanStatus status, String decidedBy, String rejectReason) {
        if (!plans.markDecided(planId, status, decidedBy, LocalDateTime.now(), rejectReason)) {
            // Someone else decided or recalculated between reading and claiming
            throw new PlanNotPendingException(planId, null);
        }
    }
}