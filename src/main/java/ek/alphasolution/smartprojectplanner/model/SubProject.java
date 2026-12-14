package ek.alphasolution.smartprojectplanner.model;
//
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Et delprojekt under et projekt. Timerne beregnes ud fra opgaverne.
 */
public class SubProject {

    private int subProjectId;
    private int projectId;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<Task> tasks = new ArrayList<>();

    public SubProject() {
    }

    public SubProject(int subProjectId, int projectId, String name, String description,
                      LocalDate startDate, LocalDate endDate) {
        this.subProjectId = subProjectId;
        this.projectId = projectId;
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public double getTotalHours() {
        return tasks.stream().mapToDouble(Task::getTotalHours).sum();
    }

    public double getRemainingHours() {
        return tasks.stream().mapToDouble(Task::getRemainingHours).sum();
    }

    public int getSubProjectId() { return subProjectId; }
    public void setSubProjectId(int subProjectId) { this.subProjectId = subProjectId; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public List<Task> getTasks() { return tasks; }
    public void setTasks(List<Task> tasks) { this.tasks = tasks; }
}

