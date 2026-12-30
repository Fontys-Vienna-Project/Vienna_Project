package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.persistence;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.PlanStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "optimization_plan")
public class OptimizationPlanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "run_id", nullable = false, length = 32)
    private String runId;

    @Column(name = "strategy", nullable = false, length = 32)
    private String strategy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private PlanStatus status;

    @Column(name = "baseline_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal baselineCost;

    @Column(name = "optimized_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal optimizedCost;

    @Column(name = "cost_per_km", nullable = false, precision = 10, scale = 4)
    private BigDecimal costPerKm;

    @Column(name = "cost_per_tonne_km", nullable = false, precision = 10, scale = 4)
    private BigDecimal costPerTonneKm;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false, length = 100)
    private String createdBy;

    @Column(name = "decided_at")
    private LocalDateTime decidedAt;

    @Column(name = "decided_by", length = 100)
    private String decidedBy;

    @Column(name = "reject_reason", length = 500)
    private String rejectReason;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<OptimizationPlanAssignmentEntity> assignments = new ArrayList<>();

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<OptimizationPlanUnmetEntity> unmetOrders = new ArrayList<>();

    protected OptimizationPlanEntity() {
    }

    public OptimizationPlanEntity(String runId,
                                  String strategy,
                                  PlanStatus status,
                                  BigDecimal baselineCost,
                                  BigDecimal optimizedCost,
                                  BigDecimal costPerKm,
                                  BigDecimal costPerTonneKm,
                                  LocalDateTime createdAt,
                                  String createdBy) {
        this.runId = runId;
        this.strategy = strategy;
        this.status = status;
        this.baselineCost = baselineCost;
        this.optimizedCost = optimizedCost;
        this.costPerKm = costPerKm;
        this.costPerTonneKm = costPerTonneKm;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
    }

    /** Adds an assignment and links it to this plan, so both sides of the relation agree. */
    public void addAssignment(OptimizationPlanAssignmentEntity assignment) {
        assignment.setPlan(this);
        assignments.add(assignment);
    }

    /** Adds an unmet order and links it to this plan. */
    public void addUnmetOrder(OptimizationPlanUnmetEntity unmet) {
        unmet.setPlan(this);
        unmetOrders.add(unmet);
    }

    public Long getId() {
        return id;
    }

    public String getRunId() {
        return runId;
    }

    public String getStrategy() {
        return strategy;
    }

    public PlanStatus getStatus() {
        return status;
    }

    public BigDecimal getBaselineCost() {
        return baselineCost;
    }

    public BigDecimal getOptimizedCost() {
        return optimizedCost;
    }

    public BigDecimal getCostPerKm() {
        return costPerKm;
    }

    public BigDecimal getCostPerTonneKm() {
        return costPerTonneKm;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }

    public String getDecidedBy() {
        return decidedBy;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public List<OptimizationPlanAssignmentEntity> getAssignments() {
        return assignments;
    }

    public List<OptimizationPlanUnmetEntity> getUnmetOrders() {
        return unmetOrders;
    }
}