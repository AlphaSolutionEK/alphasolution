package ek.alphasolution.smartprojectplanner.model;
//
/**
 * Status på opgaver og delopgaver. Svarer til kolonnen status i databasen (NOT_STARTED, IN_PROGRESS, COMPLETED).
 */
public enum Status {
    NOT_STARTED("Ikke startet"),
    IN_PROGRESS("I gang"),
    COMPLETED("Færdig");

    private final String displayName;

    Status(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
