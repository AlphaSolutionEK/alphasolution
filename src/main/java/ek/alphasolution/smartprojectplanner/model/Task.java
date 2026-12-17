package ek.alphasolution.smartprojectplanner.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * En opgave under et delprojekt.
 * Har opgaven delopgaver, er dens timer summen af dem.
 * Har den ingen delopgaver,, bruges dens egne estimerede timer.
 */
public class Task {

    private int taskId;
    private int subProjectId;
    private String name;
    private String description;
    private Double estimatedHours; // null, hvis timerne kommer fra delopgaverne
    private LocalDate startDate;
    private LocalDate endDate;
    private Status status = Status.NOT_STARTED;
    private Integer employeeId; // null = ikke tildelt
    private Integer skillId;    // null = ingen krævet kompetence
    private List<SubTask> subTasks = new ArrayList<>();

    public Task() {
    }

    public Task(int taskId, int subProjectId, String name, String description, Double estimatedHours,
                LocalDate startDate, LocalDate endDate, Status status, Integer employeeId, Integer skillId) {
        this.taskId = taskId;
        this.subProjectId = subProjectId;
        this.name = name;
        this.description = description;
        this.estimatedHours = estimatedHours;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.employeeId = employeeId;
        this.skillId = skillId;
    }

    public boolean hasSubTasks() {
        return !subTasks.isEmpty();
    }

    /** Samlede estimerede timer for opgaven. */
    public double getTotalHours() {
        if (hasSubTasks()) {
            return subTasks.stream().mapToDouble(SubTask::getEstimatedHours).sum();
        }
        return estimatedHours == null ? 0 : estimatedHours;
    }

    /**
     * US 17: Opgaven er forsinket, hvis slutdatoen er passeret, og der stadig er timer tilbage.
     * today sendes med som parameter, så metoden kan testes med en fast dato.
     */
    public boolean isOverdue(LocalDate today) {
        return endDate != null && endDate.isBefore(today) && getRemainingHours() > 0;
    }

    /** Timer der mangler (færdige delopgaver/opgaver tæller ikke med). */
    public double getRemainingHours() {
        if (hasSubTasks()) {
            return subTasks.stream().mapToDouble(SubTask::getRemainingHours).sum();
        }
        return status == Status.DONE ? 0 : getTotalHours();
    }

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }

    public int getSubProjectId() { return subProjectId; }
    public void setSubProjectId(int subProjectId) { this.subProjectId = subProjectId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(Double estimatedHours) { this.estimatedHours = estimatedHours; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Integer getEmployeeId() { return employeeId; }
    public void setEmployeeId(Integer employeeId) { this.employeeId = employeeId; }

    public Integer getSkillId() { return skillId; }
    public void setSkillId(Integer skillId) { this.skillId = skillId; }

    public List<SubTask> getSubTasks() { return subTasks; }
    public void setSubTasks(List<SubTask> subTasks) { this.subTasks = subTasks; }
}
