package ek.alphasolution.smartprojectplanner.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Et projekt – toppen af hierarkiet Projekt → Delprojekt → Opgave → Delopgave.
 * Samlede timer gemmes ikke i databasen, men beregnes ud fra delprojekterne (3. normalform).
 */
public class Project {

    private int projectId;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate deadline;
    private Status status = Status.NOT_STARTED;//gg
    private Integer managerId; // projektleder; null hvis ingen
    private List<SubProject> subProjects = new ArrayList<>();

    public Project() {
    }
    /** Konstruktør med status (bruges af ProjectRepository). */
    public Project(int projectId, String name, String description,
                   LocalDate startDate, LocalDate endDate, Status status, Integer managerId) {
        this(projectId, name, description, startDate, endDate, managerId);
        this.status = status;
    }

    public Project(int projectId, String name, String description,
                   LocalDate startDate, LocalDate deadline, Integer managerId) {
        this.projectId = projectId;
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.deadline = deadline;
        this.managerId = managerId;
    }

    /** Samlede estimerede timer for hele projektet. */
    public double getTotalHours() {
        return subProjects.stream().mapToDouble(SubProject::getTotalHours).sum();
    }

    /** Timer der mangler at blive lavet. */
    public double getRemainingHours() {
        return subProjects.stream().mapToDouble(SubProject::getRemainingHours).sum();
    }

    /** Hvor stor en del af timerne der er færdige, i procent (0-100). */
    public int getProgressPercent() {
        double total = getTotalHours();
        if (total == 0) {
            return 0;
        }
        return (int) Math.round((total - getRemainingHours()) / total * 100);
    }

    /** US 17: Antal forsinkede opgaver i hele projektet. */
    public int countOverdueTasks(LocalDate today) {
        int count = 0;
        for (SubProject subProject : subProjects) {
            for (Task task : subProject.getTasks()) {
                if (task.isOverdue(today)) {
                    count++;
                }
            }
        }
        return count;
    }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public Integer getManagerId() { return managerId; }
    public void setManagerId(Integer managerId) { this.managerId = managerId; }

    public List<SubProject> getSubProjects() { return subProjects; }
    public void setSubProjects(List<SubProject> subProjects) { this.subProjects = subProjects; }
    /** Slutdato = projektets deadline (samme felt, to navne). */
    public LocalDate getEndDate() { return deadline; }
    public void setEndDate(LocalDate endDate) { this.deadline = endDate; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
