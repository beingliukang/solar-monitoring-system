package com.solar.enums;

/**
 * Lifecycle workflow status for hardware maintenance tickets.
 */
public enum TicketStatus {
    OPEN("Open", "badge-danger"),
    IN_PROGRESS("In Progress", "badge-warning"),
    RESOLVED("Resolved", "badge-success"),
    CLOSED("Closed", "badge-muted");

    private final String label;
    private final String badgeClass;

    TicketStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public static TicketStatus fromString(String text) {
        if (text == null) return OPEN;
        for (TicketStatus s : TicketStatus.values()) {
            if (s.name().equalsIgnoreCase(text.trim())) {
                return s;
            }
        }
        return OPEN;
    }
}
