package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "optimization_plan_unmet")
public class OptimizationPlanUnmetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private OptimizationPlanEntity plan;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "store_name", nullable = false)
    private String storeName;

    @Column(name = "reason", nullable = false)
    private String reason;

    protected OptimizationPlanUnmetEntity() {
    }

    public OptimizationPlanUnmetEntity(Long orderId, String storeName, String reason) {
        this.orderId = orderId;
        this.storeName = storeName;
        this.reason = reason;
    }

    void setPlan(OptimizationPlanEntity plan) {
        this.plan = plan;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getStoreName() {
        return storeName;
    }

    public String getReason() {
        return reason;
    }
}