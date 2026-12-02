package com.solar.enums;

/**
 * Electricity pricing tariff categories for Time-of-Use rate schedules.
 */
public enum TariffCategory {
    OFF_PEAK("Off-Peak", "badge-success"),
    STANDARD("Standard", "badge-info"),
    PEAK("Peak Demand", "badge-danger");

    private final String label;
    private final String badgeClass;

    TariffCategory(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public static TariffCategory fromString(String text) {
        if (text == null) return STANDARD;
        for (TariffCategory c : TariffCategory.values()) {
            if (c.name().equalsIgnoreCase(text.trim())) {
                return c;
            }
        }
        return STANDARD;
    }
}
