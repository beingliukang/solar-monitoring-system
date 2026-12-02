package com.solar.model;

import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Model entity representing a hardware maintenance ticket and service diagnostic record.
 */
public class MaintenanceTicket implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String ticketCode;
    private Long deviceId;
    private String title;
    private TicketSeverity severity;
    private String description;
    private String assignedTo;
    private TicketStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;

    // Transient joined metadata
    private String deviceCode;
    private String deviceName;
    private String deviceLocation;

    public MaintenanceTicket() {
        this.severity = TicketSeverity.MEDIUM;
        this.status = TicketStatus.OPEN;
    }

    public MaintenanceTicket(Long id, String ticketCode, Long deviceId, String title,
                             TicketSeverity severity, String description, String assignedTo,
                             TicketStatus status, LocalDateTime createdAt, LocalDateTime updatedAt,
                             LocalDateTime resolvedAt) {
        this.id = id;
        this.ticketCode = ticketCode;
        this.deviceId = deviceId;
        this.title = title;
        this.severity = severity != null ? severity : TicketSeverity.MEDIUM;
        this.description = description;
        this.assignedTo = assignedTo;
        this.status = status != null ? status : TicketStatus.OPEN;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.resolvedAt = resolvedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTicketCode() { return ticketCode; }
    public void setTicketCode(String ticketCode) { this.ticketCode = ticketCode; }

    public Long getDeviceId() { return deviceId; }
    public void setDeviceId(Long deviceId) { this.deviceId = deviceId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public TicketSeverity getSeverity() { return severity; }
    public void setSeverity(TicketSeverity severity) { this.severity = severity; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }

    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }

    public String getDeviceCode() { return deviceCode; }
    public void setDeviceCode(String deviceCode) { this.deviceCode = deviceCode; }

    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }

    public String getDeviceLocation() { return deviceLocation; }
    public void setDeviceLocation(String deviceLocation) { this.deviceLocation = deviceLocation; }
}
