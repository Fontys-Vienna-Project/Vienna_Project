package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.OptimizationPlanRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.WaveDataProvider;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.WaveOrder;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.PlanStatus;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderDemand;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderLine;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.StockEntry;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.WarehouseSite;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RunOptimizationServiceTest {

    private static final long MILK = 1L;
    private static final WarehouseSite VIENNA = new WarehouseSite(1L, "Vienna Central", 48.2100, 16.3700);

    private final FakePlanRepository plans = new FakePlanRepository();

    @Test
    void plansOrdersWithStoreAndWarehouseNames() {
        FakeWaveData data = new FakeWaveData(
                List.of(new WaveOrder(order(10L, 5), "Store Favoriten")),
                List.of(VIENNA),
                List.of(new StockEntry(VIENNA.warehouseId(), MILK, 10)));

        OptimizationPlan plan = service(data).createPlan("admin");

        assertEquals(1, plan.assignments().size());
        assertEquals("Store Favoriten", plan.assignments().get(0).storeName());
        assertEquals("Vienna Central", plan.assignments().get(0).warehouseName());
        assertEquals("BASELINE", plan.strategy());
        assertTrue(plan.runId().startsWith("RUN-"));
    }

    @Test
    void storesTheNewPlanAsPendingWithTheUserWhoRequestedIt() {
        FakeWaveData data = new FakeWaveData(
                List.of(new WaveOrder(order(10L, 5), "Store Favoriten")),
                List.of(VIENNA),
                List.of(new StockEntry(VIENNA.warehouseId(), MILK, 10)));

        OptimizationPlan plan = service(data).createPlan("admin");

        assertNotNull(plan.id());
        assertEquals(PlanStatus.PENDING, plan.status());
        assertEquals("admin", plan.createdBy());
        assertNotNull(plan.createdAt());
        assertEquals(1, plans.saved.size());
    }

    @Test
    void replacesThePendingPlanBeforeStoringTheNewOne() {
        FakeWaveData data = new FakeWaveData(List.of(), List.of(VIENNA), List.of());

        service(data).createPlan("admin");

        // The order matters: the database allows only one pending plan at a time
        assertEquals(List.of("supersedePending", "save"), plans.calls);
    }

    @Test
    void ordersWithoutStockAreUnmetWithTheirStoreName() {
        FakeWaveData data = new FakeWaveData(
                List.of(new WaveOrder(order(10L, 50), "Store Favoriten")),
                List.of(VIENNA),
                List.of(new StockEntry(VIENNA.warehouseId(), MILK, 10)));

        OptimizationPlan plan = service(data).createPlan("admin");

        assertTrue(plan.assignments().isEmpty());
        assertEquals("Store Favoriten", plan.unmetOrders().get(0).storeName());
    }

    @Test
    void anEmptyWaveDoesNotAskTheInventory() {
        FakeWaveData data = new FakeWaveData(List.of(), List.of(VIENNA), List.of());

        OptimizationPlan plan = service(data).createPlan("admin");

        assertTrue(plan.assignments().isEmpty());
        assertEquals(0, data.stockRequests);
    }

    @Test
    void aPlanNeedsTheUserWhoRequestsIt() {
        FakeWaveData data = new FakeWaveData(List.of(), List.of(VIENNA), List.of());

        assertThrows(IllegalArgumentException.class, () -> service(data).createPlan(" "));
        assertTrue(plans.calls.isEmpty());
    }

    private RunOptimizationService service(FakeWaveData data) {
        return new RunOptimizationService(data, plans, 0.20, 0.10);
    }

    private static OrderDemand order(long orderId, int quantity) {
        return new OrderDemand(orderId, 100L, 48.2082, 16.3738, List.of(new OrderLine(MILK, quantity, 1.0)));
    }

    /** Stands in for the other modules, so the service can be tested without a database. */
    private static final class FakeWaveData implements WaveDataProvider {
        private final List<WaveOrder> orders;
        private final List<WarehouseSite> warehouses;
        private final List<StockEntry> stock;
        int stockRequests;

        FakeWaveData(List<WaveOrder> orders, List<WarehouseSite> warehouses, List<StockEntry> stock) {
            this.orders = orders;
            this.warehouses = warehouses;
            this.stock = stock;
        }

        @Override
        public List<WaveOrder> pendingOrders() {
            return orders;
        }

        @Override
        public List<WarehouseSite> activeWarehouses() {
            return warehouses;
        }

        @Override
        public List<StockEntry> availableStock(Collection<Long> productIds, Collection<Long> warehouseIds) {
            stockRequests++;
            return stock;
        }
    }

    /** Keeps plans in a list and remembers which methods were called, in which order. */
    private static final class FakePlanRepository implements OptimizationPlanRepository {
        final List<String> calls = new ArrayList<>();
        final List<OptimizationPlan> saved = new ArrayList<>();
        private long nextId = 1;

        @Override
        public OptimizationPlan save(OptimizationPlan plan) {
            calls.add("save");
            OptimizationPlan stored = new OptimizationPlan(
                    nextId++, plan.runId(), plan.strategy(), plan.status(),
                    plan.baselineCost(), plan.optimizedCost(), plan.costPerKm(), plan.costPerTonneKm(),
                    plan.createdAt(), plan.createdBy(), plan.decidedAt(), plan.decidedBy(), plan.rejectReason(),
                    plan.assignments(), plan.unmetOrders());
            saved.add(stored);
            return stored;
        }

        @Override
        public Optional<OptimizationPlan> findLatest() {
            return saved.isEmpty() ? Optional.empty() : Optional.of(saved.get(saved.size() - 1));
        }

        @Override
        public Optional<OptimizationPlan> findById(Long id) {
            return saved.stream().filter(plan -> plan.id().equals(id)).findFirst();
        }

        @Override
        public void supersedePending() {
            calls.add("supersedePending");
        }

        @Override
        public boolean markDecided(Long planId,
                                   PlanStatus newStatus,
                                   String decidedBy,
                                   LocalDateTime decidedAt,
                                   String rejectReason) {
            throw new UnsupportedOperationException("Not used when creating a plan");
        }
    }
}