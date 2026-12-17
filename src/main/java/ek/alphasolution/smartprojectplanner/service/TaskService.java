package ek.alphasolution.smartprojectplanner.service;

import ek.alphasolution.smartprojectplanner.model.Status;
import ek.alphasolution.smartprojectplanner.model.SubProject;
import ek.alphasolution.smartprojectplanner.model.SubTask;
import ek.alphasolution.smartprojectplanner.model.Task;
import ek.alphasolution.smartprojectplanner.repository.ProjectRepository;
import ek.alphasolution.smartprojectplanner.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * Forretningslogik for opgaver og delopgaver: hent, opret, rediger, skift status og slet,
 * med validering af navn, datoer og timer.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    // ------------------------------------------------------------------
    // Opgaver
    // ------------------------------------------------------------------

    /** Alle opgaver i et delprojekt, med delopgaver indlæst. */
    public List<Task> getTasksForSubProject(int subProjectId) {
        List<Task> tasks = taskRepository.findBySubProjectId(subProjectId);
        for (Task task : tasks) {
            task.setSubTasks(taskRepository.findSubTasksByTaskId(task.getTaskId()));
        }
        return tasks;
    }

    /** Én opgave med delopgaver indlæst. Kaster IllegalArgumentException, hvis den ikke findes. */
    public Task getTask(int taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Opgaven findes ikke (id " + taskId + ")"));
        task.setSubTasks(taskRepository.findSubTasksByTaskId(taskId));
        return task;
    }

    /** Gemmer en ny opgave (id 0) eller opdaterer en eksisterende. Returnerer opgavens id. */
    public int saveTask(Task task) {
        validateName(task.getName());
        validateDates(task.getStartDate(), task.getEndDate());
        if (task.getEstimatedHours() != null && task.getEstimatedHours() < 0) {
            throw new IllegalArgumentException("Estimerede timer kan ikke være negative");
        }
        if (task.getStatus() == null) {
            task.setStatus(Status.NOT_STARTED);
        }
        // Opgaven skal ligge inden for delprojektets periode (kan ikke tjekkes i databasen)
        SubProject subProject = projectRepository.findSubProjectById(task.getSubProjectId())
                .orElseThrow(() -> new IllegalArgumentException("Delprojektet findes ikke"));
        if (task.getStartDate().isBefore(subProject.getStartDate()) || task.getEndDate().isAfter(subProject.getEndDate())) {
            throw new IllegalArgumentException("Datoerne skal ligge inden for delprojektets periode ("
                    + subProject.getStartDate() + " til " + subProject.getEndDate() + ")");
        }
        if (task.getTaskId() == 0) {
            return taskRepository.save(task);
        }
        taskRepository.update(task);
        return task.getTaskId();
    }

    public void updateTaskStatus(int taskId, Status status) {
        taskRepository.updateStatus(taskId, status);
    }

    /** Sletter opgaven. Delopgaver og tildelinger slettes af databasen (ON DELETE CASCADE). */
    public void deleteTask(int taskId) {
        taskRepository.deleteById(taskId);
    }

    // ------------------------------------------------------------------
    // Delopgaver
    // ------------------------------------------------------------------

    public void addSubTask(int taskId, String name, double estimatedHours) {
        validateName(name);
        if (estimatedHours <= 0) {
            throw new IllegalArgumentException("Delopgavens timer skal være større end 0");
        }
        taskRepository.saveSubTask(new SubTask(0, taskId, name.trim(), estimatedHours,
                null, null, Status.NOT_STARTED, null));
    }

    /** Finder en delopgave under opgaven. Kaster IllegalArgumentException, hvis den ikke findes. */
    public SubTask getSubTask(int taskId, int subTaskId) {
        for (SubTask subTask : taskRepository.findSubTasksByTaskId(taskId)) {
            if (subTask.getSubTaskId() == subTaskId) {
                return subTask;
            }
        }
        throw new IllegalArgumentException("Delopgaven findes ikke (id " + subTaskId + ")");
    }

    /** US 6: Rediger navn og timer på en delopgave. Samme regler som når den oprettes. */
    public void updateSubTask(int subTaskId, String name, double estimatedHours) {
        validateName(name);
        if (estimatedHours <= 0) {
            throw new IllegalArgumentException("Delopgavens timer skal være større end 0");
        }
        taskRepository.updateSubTask(subTaskId, name.trim(), estimatedHours);
    }

    public void updateSubTaskStatus(int subTaskId, Status status) {
        taskRepository.updateSubTaskStatus(subTaskId, status);
    }

    public void deleteSubTask(int subTaskId) {
        taskRepository.deleteSubTaskById(subTaskId);
    }

    // ------------------------------------------------------------------
    // Validering f
    // ------------------------------------------------------------------

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Navn skal udfyldes");
        }
    }

    private void validateDates(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start- og slutdato skal udfyldes");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Slutdatoen kan ikke ligge før startdatoen");
        }
    }
}
