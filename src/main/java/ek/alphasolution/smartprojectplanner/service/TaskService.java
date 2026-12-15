package ek.alphasolution.smartprojectplanner.service;

import ek.alphasolution.smartprojectplanner.model.Status;
import ek.alphasolution.smartprojectplanner.model.SubProject;
import ek.alphasolution.smartprojectplanner.model.SubTask;
import ek.alphasolution.smartprojectplanner.model.Task;
import ek.alphasolution.smartprojectplanner.repository.ProjectRepository;
import ek.alphasolution.smartprojectplanner.repository.TaskRepository;
import org.springframework.stereotype.Service;

/**
 * Forretningslogik for opgaver og delopgaver.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    /** Returnerer delprojektet, eller null hvis det ikke findes. */
    public SubProject getSubProject(int subProjectId) {
        return projectRepository.findSubProjectById(subProjectId);
    }

    /** Returnerer opgaven, eller null hvis den ikke findes. */
    public Task getTask(int taskId) {
        return taskRepository.findById(taskId);
    }

    /** Finder id'et på det projekt, som opgaven hører til (opgave → delprojekt → projekt). */
    public int getProjectIdForTask(Task task) {
        SubProject subProject = projectRepository.findSubProjectById(task.getSubProjectId());
        return subProject.getProjectId();
    }

    /** US 4: Opret opgave under et delprojekt. */
    public void createTask(Task task) {
        if (task.getStartDate() == null || task.getEndDate() == null) {
            throw new IllegalArgumentException("Udfyld både start- og slutdato.");
        }
        if (task.getEndDate().isBefore(task.getStartDate())) {
            throw new IllegalArgumentException("Slutdatoen kan ikke ligge før startdatoen.");
        }

        // Opgaven skal ligge inden for delprojektets periode.
        SubProject subProject = projectRepository.findSubProjectById(task.getSubProjectId());
        if (task.getStartDate().isBefore(subProject.getStartDate())
                || task.getEndDate().isAfter(subProject.getEndDate())) {
            throw new IllegalArgumentException("Opgaven skal ligge inden for delprojektets periode ("
                    + subProject.getStartDate() + " til " + subProject.getEndDate() + ").");
        }
        if (task.getEstimatedHours() == null || task.getEstimatedHours() < 0) {
            throw new IllegalArgumentException("Estimerede timer skal være 0 eller mere.");
        }
        task.setStatus(Status.NOT_STARTED);
        taskRepository.save(task);
    }

    /** US 5: Opret delopgave under en opgave. */
    public void createSubTask(SubTask subTask) {
        if (subTask.getEstimatedHours() < 0) {
            throw new IllegalArgumentException("Estimerede timer skal være 0 eller mere.");
        }
        subTask.setStatus(Status.NOT_STARTED);
        taskRepository.saveSubTask(subTask);
    }
}
