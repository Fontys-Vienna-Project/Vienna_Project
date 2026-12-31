package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.integration;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_interfaces.InsufficientStockException;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_interfaces.StockReservation;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.PlanFulfillment;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.PlanOutdatedException;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.application.ports.in.GetEligibleOrdersUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.application.ports.in.StartOrderProcessingUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.Order;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrdersNoLongerPendingException;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Carries out an accepted plan in the other modules: reserves stock in the inventory
 * and starts processing the orders. Their exceptions become PlanOutdatedException,
 * so the optimization module does not need to know them.
 */
@Component
public class PlanFulfillmentAdapter implements PlanFulfillment {

    private final GetEligibleOrdersUseCase eligibleOrders;
    private final StockReservation stockReservation;
    private final StartOrderProcessingUseCase startOrderProcessing;

    public PlanFulfillmentAdapter(GetEligibleOrdersUseCase eligibleOrders,
                                  StockReservation stockReservation,
                                  StartOrderProcessingUseCase startOrderProcessing) {
        this.eligibleOrders = eligibleOrders;
        this.stockReservation = stockReservation;
        this.startOrderProcessing = startOrderProcessing;
    }

    @Override
    public Map<Long, List<OrderedProduct>> pendingOrderProducts(Collection<Long> orderIds) {
        Set<Long> wanted = Set.copyOf(orderIds);

        // The order module only offers all pending orders so far; fine for the size of a wave
        return eligibleOrders.getEligibleOrders().stream()
                .filter(order -> wanted.contains(order.getId()))
                .collect(Collectors.toMap(Order::getId, order -> order.getItems().stream()
                        .map(item -> new OrderedProduct(item.getProductId(), item.getQuantity()))
                        .toList()));
    }

    @Override
    public void reserveStock(Long productId, Long warehouseId, int quantity) {
        try {
            stockReservation.reserve(productId, warehouseId, quantity);
        } catch (InsufficientStockException e) {
            throw new PlanOutdatedException(e.getMessage());
        }
    }

    @Override
    public void startProcessing(Collection<Long> orderIds) {
        try {
            startOrderProcessing.startProcessing(orderIds);
        } catch (OrdersNoLongerPendingException e) {
            throw new PlanOutdatedException(e.getMessage());
        }
    }
}