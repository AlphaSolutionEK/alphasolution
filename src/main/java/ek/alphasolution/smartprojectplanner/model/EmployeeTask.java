package ek.alphasolution.smartprojectplanner.model;

/**
 * US 18: Én af medarbejderens opgaver, med det siden "Mine opgaver" skal vise:
 * opgaven, hvilket projekt den hører til, og hvor mange timer medarbejderen er tildelt.
 */
public class EmployeeTask {

    private final Task task;
    private final int projectId;
    private final String projectName;
    private final double assignedHours;

    public EmployeeTask(Task task, int projectId, String projectName, double assignedHours) {
        this.task = task;
        this.projectId = projectId;
        this.projectName = projectName;
        this.assignedHours = assignedHours;
    }

    public Task getTask() { return task; }
    public int getProjectId() { return projectId; }
    public String getProjectName() { return projectName; }
    public double getAssignedHours() { return assignedHours; }
}
