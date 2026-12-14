package ek.alphasolution.smartprojectplanner.model;

import java.time.LocalDate;

/**
 * En delopgave – det laveste niveau i hierarkiet. Har altid estimerede timer.
 */
public class SubTask {

    private int subTaskId;
    private int taskId;
    private String name;
    private double estimatedHours;
    private LocalDate startDate;
    private LocalDate endDate;
    private Status status = Status.NOT_STARTED;
    private Integer employeeId; // null = ikke tildelt

    public SubTask() {
    }

    public SubTask(int subTaskId, int taskId, String name, double estimatedHours,
                   LocalDate startDate, LocalDate endDate, Status status, Integer employeeId) {
        this.subTaskId = subTaskId;
        this.taskId = taskId;
        this.name = name;
        this.estimatedHours = estimatedHours;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.employeeId = employeeId;
    }

    /** Timer der mangler: 0 hvis delopgaven er færdig. */
    public double getRemainingHours() {
        return status == Status.COMPLETED ? 0 : estimatedHours;
    }

    public int getSubTaskId() { return subTaskId; }
    public void setSubTaskId(int subTaskId) { this.subTaskId = subTaskId; }

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(double estimatedHours) { this.estimatedHours = estimatedHours; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Integer getEmployeeId() { return employeeId; }
    public void setEmployeeId(Integer employeeId) { this.employeeId = employeeId; }
}//
