package com.solar.model;

import com.solar.enums.TariffCategory;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Model entity representing an electricity Time-of-Use tariff period.
 */
public class TariffPeriod implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private Long id;
    private String name;
    private LocalTime startTime;
    private LocalTime endTime;
    private Double ratePerKwh;
    private TariffCategory category;
    private boolean active;
    private LocalDateTime createdAt;

    public TariffPeriod() {
        this.category = TariffCategory.STANDARD;
        this.active = true;
    }

    public TariffPeriod(Long id, String name, LocalTime startTime, LocalTime endTime,
                        Double ratePerKwh, TariffCategory category, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.startTime = startTime;
        this.endTime = endTime;
        this.ratePerKwh = ratePerKwh;
        this.category = category;
        this.active = active;
        this.createdAt = createdAt;
    }

    /**
     * Determines whether the given time falls within this tariff period,
     * including overnight intervals that wrap around midnight (e.g., 22:00 to 06:00).
     */
    public boolean coversTime(LocalTime time) {
        if (!active || startTime == null || endTime == null || time == null) {
            return false;
        }
        if (startTime.isBefore(endTime)) {
            // Standard daytime interval: [start, end)
            return !time.isBefore(startTime) && time.isBefore(endTime);
        } else {
            // Overnight interval across midnight: [start, 23:59:59] OR [00:00:00, end)
            return !time.isBefore(startTime) || time.isBefore(endTime);
        }
    }

    public String getFormattedRange() {
        if (startTime == null || endTime == null) return "N/A";
        return startTime.format(TIME_FMT) + " - " + endTime.format(TIME_FMT);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public Double getRatePerKwh() { return ratePerKwh; }
    public void setRatePerKwh(Double ratePerKwh) { this.ratePerKwh = ratePerKwh; }

    public TariffCategory getCategory() { return category; }
    public void setCategory(TariffCategory category) { this.category = category; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
