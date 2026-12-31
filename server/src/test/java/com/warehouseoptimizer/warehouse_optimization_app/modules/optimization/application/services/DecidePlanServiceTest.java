package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan.PlannedAssignment;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.OptimizationPlanRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.PlanFulfillment;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.PlanStatus;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.PlanNotFoundException;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.PlanNotPendingException;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.PlanOutdatedException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DecidePlanServiceTest {

    private static final long PLAN_ID = 7L;

    private final FakePlans plans = new FakePlans();
    private final FakeFulfillment fulfillment = new FakeFulfillment();
    private final DecidePlanService service = new DecidePlanService(plans, fulfillment);

    @Test
    void acceptReservesStockForEveryOrderAndStartsProcessing() {
        plans.store(plan(PlanStatus.PENDING, assignment(1L, 13L), assignment(2L, 12L)));
        fulfillment.products.put(1L, List.of(new PlanFulfillment.OrderedProduct(100L, 10)));
        fulfillment.products.put(2L, List.of(
                new PlanFulfillment.OrderedProduct(100L, 5),
                new PlanFulfillment.OrderedProduct(200L, 3)));

        OptimizationPlan accepted = service.accept(PLAN_ID, "manager");

        assertEquals(PlanStatus.ACCEPTED, accepted.status());
        assertEquals("manager", accepted.decidedBy());
        assertNotNull(accepted.decidedAt());
        assertEquals(List.of(
                "reserve product 100 in warehouse 13 x10",
                "reserve product 100 in warehouse 12 x5",
                "reserve product 200 in warehouse 12 x3",
                "start processing [1, 2]"), fulfillment.calls);
    }

    @Test
    void acceptFailsWhenAnOrderIsNoLongerPending() {
        plans.store(plan(PlanStatus.PENDING, assignment(1L, 13L), assignment(2L, 12L)));
        fulfillment.products.put(1L, List.of(new PlanFulfillment.OrderedProduct(100L, 10)));
        // Order 2 is missing: someone else processed or cancelled it in the meantime

        PlanOutdatedException ex = assertThrows(PlanOutdatedException.class, () -> service.accept(PLAN_ID, "manager"));

        assertTrue(ex.getMessage().contains("Order #2"));
    }

    @Test
    void aDecidedPlanCannotBeAcceptedAgain() {
        plans.store(plan(PlanStatus.REJECTED, assignment(1L, 13L)));

        assertThrows(PlanNotPendingException.class, () -> service.accept(PLAN_ID, "manager"));
        assertTrue(fulfillment.calls.isEmpty());
    }

    @Test
    void anUnknownPlanCannotBeAccepted() {
        assertThrows(PlanNotFoundException.class, () -> service.accept(PLAN_ID, "manager"));
    }

    @Test
    void rejectStoresTheTrimmedReasonAndLeavesTheOrdersAlone() {
        plans.store(plan(PlanStatus.PENDING, assignment(1L, 13L)));

        OptimizationPlan rejected = service.reject(PLAN_ID, "manager", "  Too expensive  ");

        assertEquals(PlanStatus.REJECTED, rejected.status());
        assertEquals("Too expensive", rejected.rejectReason());
        assertEquals("manager", rejected.decidedBy());
        assertTrue(fulfillment.calls.isEmpty());
    }

    @Test
    void rejectNeedsAReason() {
        plans.store(plan(PlanStatus.PENDING, assignment(1L, 13L)));

        assertThrows(IllegalArgumentException.class, () -> service.reject(PLAN_ID, "manager", "   "));
        assertEquals(PlanStatus.PENDING, plans.findById(PLAN_ID).orElseThrow().status());
    }

    @Test
    void theReasonMustFitIntoTheDatabaseColumn() {
        plans.store(plan(PlanStatus.PENDING, assignment(1L, 13L)));
        String tooLong = "x".repeat(DecidePlanService.MAX_REASON_LENGTH + 1);

        assertThrows(IllegalArgumentException.class, () -> service.reject(PLAN_ID, "manager", tooLong));
    }

    private static OptimizationPlan plan(PlanStatus status, PlannedAssignment... assignments) {
        return new OptimizationPlan(
                PLAN_ID, "RUN-TEST", "BASELINE", status,
                10.0, 10.0, 0.20, 0.10,
                LocalDateTime.now(), "admin", null, null, null,
                List.of(assignments), List.of());
    }

    private static PlannedAssignment assignment(long orderId, long warehouseId) {
        return new PlannedAssignment(orderId, "Store", warehouseId, "Warehouse", 10.0, 5.0, 2.0, 0.01, 2.01);
    }

    /** Keeps plans in a map and changes them like the real repository does. */
    private static final class FakePlans implements OptimizationPlanRepository {
        private final Map<Long, OptimizationPlan> byId = new HashMap<>();

        void store(OptimizationPlan plan) {
            byId.put(plan.id(), plan);
        }

        @Override
        public OptimizationPlan save(OptimizationPlan plan) {
            throw new UnsupportedOperationException("Not used when deciding on a plan");
        }

        @Override
        public Optional<OptimizationPlan> findLatest() {
            return Optional.empty();
        }

        @Override
        public Optional<OptimizationPlan> findById(Long id) {
            return Optional.ofNullable(byId.get(id));
        }

        @Override
        public void supersedePending() {
        }

        @Override
        public boolean markDecided(Long planId,
                                   PlanStatus newStatus,
                                   String decidedBy,
                                   LocalDateTime decidedAt,
                                   String rejectReason) {
            OptimizationPlan plan = byId.get(planId);
            if (plan == null || plan.status() != PlanStatus.PENDING) {
                return false;
            }
            byId.put(planId, new OptimizationPlan(
                    plan.id(), plan.runId(), plan.strategy(), newStatus,
                    plan.baselineCost(), plan.optimizedCost(), plan.costPerKm(), plan.costPerTonneKm(),
                    plan.createdAt(), plan.createdBy(), decidedAt, decidedBy, rejectReason,
                    plan.assignments(), plan.unmetOrders()));
            return true;
        }
    }

    /** Remembers what the other modules were asked to do, in which order. */
    private static final class FakeFulfillment implements PlanFulfillment {
        final Map<Long, List<OrderedProduct>> products = new HashMap<>();
        final List<String> calls = new ArrayList<>();

        @Override
        public Map<Long, List<OrderedProduct>> pendingOrderProducts(Collection<Long> orderIds) {
            return products;
        }

        @Override
        public void reserveStock(Long productId, Long warehouseId, int quantity) {
            calls.add("reserve product " + productId + " in warehouse " + warehouseId + " x" + quantity);
        }

        @Override
        public void startProcessing(Collection<Long> orderIds) {
            calls.add("start processing " + new ArrayList<>(orderIds));
        }
    }
}