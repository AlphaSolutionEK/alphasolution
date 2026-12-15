package ek.alphasolution.smartprojectplanner.model;

/**
 * Et projekt sammen med de tal, dashboardet viser.
 * Tallene beregnes i ProjectService og gemmes ikke i databasen (3. normalform).
 */
public class ProjectOverview {

    private final Project project;
    private final double dailyHoursNeeded;
    private final double dailyCapacity;
    private final int workdaysLeft;
    private final ProjectHealth health;

    public ProjectOverview(Project project, double dailyHoursNeeded, double dailyCapacity,
                           int workdaysLeft, ProjectHealth health) {
        this.project = project;
        this.dailyHoursNeeded = dailyHoursNeeded;
        this.dailyCapacity = dailyCapacity;
        this.workdaysLeft = workdaysLeft;
        this.health = health;
    }

    public Project getProject() { return project; }
    public double getDailyHoursNeeded() { return dailyHoursNeeded; }
    public double getDailyCapacity() { return dailyCapacity; }
    public int getWorkdaysLeft() { return workdaysLeft; }
    public ProjectHealth getHealth() { return health; }
}