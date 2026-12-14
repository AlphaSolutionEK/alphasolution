package ek.alphasolution.smartprojectplanner.model;

/**
 * Status på opgaver og delopgaver. Svarer til ENUM-kolonnen status i task og subtask.
 */
public enum Status {
    NOT_STARTED("Ikke startet"),
    IN_PROGRESS("I gang"),
    DONE("Færdig");

    private final String displayName;

    Status(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
