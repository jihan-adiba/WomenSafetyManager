package model;

/**
 * Enum representing priority level for an Emergency Contact.
 * Used with radio button groups in the Emergency Contact GUI form.
 */
public enum PriorityLevel {
    HIGH("High (Call First)"),
    MEDIUM("Medium (Backup)"),
    LOW("Low (General)");

    private final String label;

    PriorityLevel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
