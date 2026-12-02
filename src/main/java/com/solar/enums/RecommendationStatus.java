package com.solar.enums;

/**
 * Lifecycle status for Smart Energy Planner recommendations.
 */
public enum RecommendationStatus {
    NEW("New", "badge-primary"),
    VIEWED("Viewed", "badge-info"),
    DISMISSED("Dismissed", "badge-muted");

    private final String label;
    private final String badgeClass;

    RecommendationStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public static RecommendationStatus fromString(String text) {
        if (text == null) return NEW;
        for (RecommendationStatus s : RecommendationStatus.values()) {
            if (s.name().equalsIgnoreCase(text.trim())) {
                return s;
            }
        }
        return NEW;
    }
}
