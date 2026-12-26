package model;

/**
 * Enum representing the severity level of a logged emergency incident.
 * Used with a JRadioButton ButtonGroup in the Incident Log GUI form.
 */
public enum IncidentSeverity {
    LOW("Low", "Minor concern or suspicious observation"),
    MEDIUM("Medium", "Uncomfortable situation requiring caution"),
    HIGH("High", "Serious threat or harassment requiring quick help"),
    CRITICAL("Critical", "Immediate danger; police/medical response needed");

    private final String label;
    private final String description;

    IncidentSeverity(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return label;
    }
}
