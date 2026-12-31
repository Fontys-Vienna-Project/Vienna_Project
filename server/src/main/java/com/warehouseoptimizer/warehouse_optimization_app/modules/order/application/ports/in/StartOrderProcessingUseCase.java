package com.warehouseoptimizer.warehouse_optimization_app.modules.order.application.ports.in;

import java.util.Collection;

/** Input port: orders that were assigned to a warehouse start processing. */
public interface StartOrderProcessingUseCase {

    /**
     * Moves the given orders from PENDING to PROCESSING, all of them or none.
     * Throws OrdersNoLongerPendingException if one of them is not pending any more.
     */
    void startProcessing(Collection<Long> orderIds);
}