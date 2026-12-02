package com.solar.model;

import com.solar.enums.DeviceStatus;
import com.solar.enums.DeviceType;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Data Transfer Object representing the algorithmic health score and diagnostics for a device.
 */
public class DeviceHealthScore implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long deviceId;
    private String deviceCode;
    private String deviceName;
    private DeviceType deviceType;
    private String location;
    private DeviceStatus status;
    private int healthScore; // 0 - 100
    private String grade; // EXCELLENT, GOOD, FAIR, CRITICAL
    private String gradeBadgeClass;
    private int activeAlertsCount;
    private int openTicketsCount;
    private LocalDateTime lastTelemetryTime;
    private Double performanceRatio; // e.g., 0.95 (95% efficiency)

    public DeviceHealthScore() {}

    public DeviceHealthScore(Long deviceId, String deviceCode, String deviceName, DeviceType deviceType,
                             String location, DeviceStatus status, int healthScore, int activeAlertsCount,
                             int openTicketsCount, LocalDateTime lastTelemetryTime, Double performanceRatio) {
        this.deviceId = deviceId;
        this.deviceCode = deviceCode;
        this.deviceName = deviceName;
        this.deviceType = deviceType;
        this.location = location;
        this.status = status;
        this.healthScore = Math.max(0, Math.min(100, healthScore));
        this.activeAlertsCount = activeAlertsCount;
        this.openTicketsCount = openTicketsCount;
        this.lastTelemetryTime = lastTelemetryTime;
        this.performanceRatio = performanceRatio;

        if (this.healthScore >= 90) {
            this.grade = "Excellent";
            this.gradeBadgeClass = "badge-success";
        } else if (this.healthScore >= 70) {
            this.grade = "Good";
            this.gradeBadgeClass = "badge-info";
        } else if (this.healthScore >= 50) {
            this.grade = "Fair";
            this.gradeBadgeClass = "badge-warning";
        } else {
            this.grade = "Critical";
            this.gradeBadgeClass = "badge-danger";
        }
    }

    public Long getDeviceId() { return deviceId; }
    public void setDeviceId(Long deviceId) { this.deviceId = deviceId; }

    public String getDeviceCode() { return deviceCode; }
    public void setDeviceCode(String deviceCode) { this.deviceCode = deviceCode; }

    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }

    public DeviceType getDeviceType() { return deviceType; }
    public void setDeviceType(DeviceType deviceType) { this.deviceType = deviceType; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public DeviceStatus getStatus() { return status; }
    public void setStatus(DeviceStatus status) { this.status = status; }

    public int getHealthScore() { return healthScore; }
    public void setHealthScore(int healthScore) { this.healthScore = healthScore; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getGradeBadgeClass() { return gradeBadgeClass; }
    public void setGradeBadgeClass(String gradeBadgeClass) { this.gradeBadgeClass = gradeBadgeClass; }

    public int getActiveAlertsCount() { return activeAlertsCount; }
    public void setActiveAlertsCount(int activeAlertsCount) { this.activeAlertsCount = activeAlertsCount; }

    public int getOpenTicketsCount() { return openTicketsCount; }
    public void setOpenTicketsCount(int openTicketsCount) { this.openTicketsCount = openTicketsCount; }

    public LocalDateTime getLastTelemetryTime() { return lastTelemetryTime; }
    public void setLastTelemetryTime(LocalDateTime lastTelemetryTime) { this.lastTelemetryTime = lastTelemetryTime; }

    public Double getPerformanceRatio() { return performanceRatio; }
    public void setPerformanceRatio(Double performanceRatio) { this.performanceRatio = performanceRatio; }
}
