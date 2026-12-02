package com.solar.enums;

/**
 * Severity levels for hardware maintenance tickets.
 */
public enum TicketSeverity {
    LOW("Low", "badge-info"),
    MEDIUM("Medium", "badge-warning"),
    HIGH("High", "badge-danger"),
    CRITICAL("Critical", "badge-danger");

    private final String label;
    private final String badgeClass;

    TicketSeverity(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public static TicketSeverity fromString(String text) {
        if (text == null) return MEDIUM;
        for (TicketSeverity s : TicketSeverity.values()) {
            if (s.name().equalsIgnoreCase(text.trim())) {
                return s;
            }
        }
        return MEDIUM;
    }
}
