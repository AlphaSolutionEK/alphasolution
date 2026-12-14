package ek.alphasolution.smartprojectplanner.model;
//
/**
 * Brugertyper i systemet. Svarer til ENUM-kolonnen employee.role i databasen.
 */
public enum Role {
    ADMIN("Administrator"),
    PROJECT_MANAGER("Projektleder"),
    EMPLOYEE("Medarbejder");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    /** Dansk navn til visning i Thymeleaf. */
    public String getDisplayName() {
        return displayName;
    }
}

