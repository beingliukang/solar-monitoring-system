package com.solar.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model entity representing daily aggregated energy telemetry and sustainability analytics.
 */
public class EnergySummary implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long ownerId;
    private LocalDate summaryDate;
    private Double solarGeneratedKwh;
    private Double gridConsumedKwh;
    private Double batteryChargeKwh;
    private Double batteryDischargeKwh;
    private Double estimatedCost;
    private Double estimatedSavings;
    private Double selfConsumptionPct;
    private Double co2AvoidedKg;
    private LocalDateTime createdAt;

    public EnergySummary() {
        this.solarGeneratedKwh = 0.0;
        this.gridConsumedKwh = 0.0;
        this.batteryChargeKwh = 0.0;
        this.batteryDischargeKwh = 0.0;
        this.estimatedCost = 0.0;
        this.estimatedSavings = 0.0;
        this.selfConsumptionPct = 0.0;
        this.co2AvoidedKg = 0.0;
    }

    public EnergySummary(Long id, Long ownerId, LocalDate summaryDate, Double solarGeneratedKwh,
                         Double gridConsumedKwh, Double batteryChargeKwh, Double batteryDischargeKwh,
                         Double estimatedCost, Double estimatedSavings, Double selfConsumptionPct,
                         Double co2AvoidedKg, LocalDateTime createdAt) {
        this.id = id;
        this.ownerId = ownerId;
        this.summaryDate = summaryDate;
        this.solarGeneratedKwh = solarGeneratedKwh != null ? solarGeneratedKwh : 0.0;
        this.gridConsumedKwh = gridConsumedKwh != null ? gridConsumedKwh : 0.0;
        this.batteryChargeKwh = batteryChargeKwh != null ? batteryChargeKwh : 0.0;
        this.batteryDischargeKwh = batteryDischargeKwh != null ? batteryDischargeKwh : 0.0;
        this.estimatedCost = estimatedCost != null ? estimatedCost : 0.0;
        this.estimatedSavings = estimatedSavings != null ? estimatedSavings : 0.0;
        this.selfConsumptionPct = selfConsumptionPct != null ? selfConsumptionPct : 0.0;
        this.co2AvoidedKg = co2AvoidedKg != null ? co2AvoidedKg : 0.0;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public LocalDate getSummaryDate() { return summaryDate; }
    public void setSummaryDate(LocalDate summaryDate) { this.summaryDate = summaryDate; }

    public Double getSolarGeneratedKwh() { return solarGeneratedKwh; }
    public void setSolarGeneratedKwh(Double solarGeneratedKwh) { this.solarGeneratedKwh = solarGeneratedKwh; }

    public Double getGridConsumedKwh() { return gridConsumedKwh; }
    public void setGridConsumedKwh(Double gridConsumedKwh) { this.gridConsumedKwh = gridConsumedKwh; }

    public Double getBatteryChargeKwh() { return batteryChargeKwh; }
    public void setBatteryChargeKwh(Double batteryChargeKwh) { this.batteryChargeKwh = batteryChargeKwh; }

    public Double getBatteryDischargeKwh() { return batteryDischargeKwh; }
    public void setBatteryDischargeKwh(Double batteryDischargeKwh) { this.batteryDischargeKwh = batteryDischargeKwh; }

    public Double getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(Double estimatedCost) { this.estimatedCost = estimatedCost; }

    public Double getEstimatedSavings() { return estimatedSavings; }
    public void setEstimatedSavings(Double estimatedSavings) { this.estimatedSavings = estimatedSavings; }

    public Double getSelfConsumptionPct() { return selfConsumptionPct; }
    public void setSelfConsumptionPct(Double selfConsumptionPct) { this.selfConsumptionPct = selfConsumptionPct; }

    public Double getCo2AvoidedKg() { return co2AvoidedKg; }
    public void setCo2AvoidedKg(Double co2AvoidedKg) { this.co2AvoidedKg = co2AvoidedKg; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
