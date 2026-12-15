package ek.alphasolution.smartprojectplanner.model;

/**
 * Et projekts "sundhed" på dashboardet. Beregnes i ProjectService og gemmes ikke i databasen.
 */
public enum ProjectHealth {
    ON_TRACK("På sporet", "green"),
    AT_RISK("I fare", "yellow"),
    LATE("Forsinket", "red"),
    COMPLETED("Færdig", "grey");

    private final String displayName;
    private final String cssClass;

    ProjectHealth(String displayName, String cssClass) {
        this.displayName = displayName;
        this.cssClass = cssClass;
    }

    public String getDisplayName() { return displayName; }

    /** Bruges som CSS-klasse i Thymeleaf, fx class="badge green". */
    public String getCssClass() { return cssClass; }
}