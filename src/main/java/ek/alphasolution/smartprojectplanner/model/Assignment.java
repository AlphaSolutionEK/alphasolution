package ek.alphasolution.smartprojectplanner.model;
//
/**
 * En medarbejder tildelt en opgave med et antal timer.
 * Svarer til tabellen assignment. En opgave kan have flere medarbejdere.
 */
public class Assignment {

    private int taskId;
    private int employeeId;
    private double assignedHours;

    public Assignment() {
    }

    public Assignment(int taskId, int employeeId, double assignedHours) {
        this.taskId = taskId;
        this.employeeId = employeeId;
        this.assignedHours = assignedHours;
    }

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public double getAssignedHours() { return assignedHours; }
    public void setAssignedHours(double assignedHours) { this.assignedHours = assignedHours; }
}
