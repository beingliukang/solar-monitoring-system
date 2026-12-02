package com.solar.enums;

/**
 * Priority levels for Smart Energy Planner recommendations.
 */
public enum RecommendationPriority {
    LOW("Low Priority", "badge-info"),
    MEDIUM("Medium Priority", "badge-warning"),
    HIGH("High Priority", "badge-danger");

    private final String label;
    private final String badgeClass;

    RecommendationPriority(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public static RecommendationPriority fromString(String text) {
        if (text == null) return MEDIUM;
        for (RecommendationPriority p : RecommendationPriority.values()) {
            if (p.name().equalsIgnoreCase(text.trim())) {
                return p;
            }
        }
        return MEDIUM;
    }
}
