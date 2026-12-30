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

import java.math.BigDecimal;

@Entity
@Table(name = "optimization_plan_assignment")
public class OptimizationPlanAssignmentEntity {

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

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "warehouse_name", nullable = false)
    private String warehouseName;

    @Column(name = "distance_km", nullable = false, precision = 10, scale = 2)
    private BigDecimal distanceKm;

    @Column(name = "weight_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal weightKg;

    @Column(name = "distance_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal distanceCost;

    @Column(name = "weight_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal weightCost;

    @Column(name = "transport_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal transportCost;

    protected OptimizationPlanAssignmentEntity() {
    }

    public OptimizationPlanAssignmentEntity(Long orderId,
                                            String storeName,
                                            Long warehouseId,
                                            String warehouseName,
                                            BigDecimal distanceKm,
                                            BigDecimal weightKg,
                                            BigDecimal distanceCost,
                                            BigDecimal weightCost,
                                            BigDecimal transportCost) {
        this.orderId = orderId;
        this.storeName = storeName;
        this.warehouseId = warehouseId;
        this.warehouseName = warehouseName;
        this.distanceKm = distanceKm;
        this.weightKg = weightKg;
        this.distanceCost = distanceCost;
        this.weightCost = weightCost;
        this.transportCost = transportCost;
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

    public Long getWarehouseId() {
        return warehouseId;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public BigDecimal getDistanceKm() {
        return distanceKm;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public BigDecimal getDistanceCost() {
        return distanceCost;
    }

    public BigDecimal getWeightCost() {
        return weightCost;
    }

    public BigDecimal getTransportCost() {
        return transportCost;
    }
}