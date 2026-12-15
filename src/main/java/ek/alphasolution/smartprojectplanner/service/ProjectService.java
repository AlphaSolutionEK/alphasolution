package ek.alphasolution.smartprojectplanner.service;

import ek.alphasolution.smartprojectplanner.model.Project;
import ek.alphasolution.smartprojectplanner.model.Status;
import ek.alphasolution.smartprojectplanner.model.SubProject;
import ek.alphasolution.smartprojectplanner.model.Task;
import ek.alphasolution.smartprojectplanner.repository.ProjectRepository;
import ek.alphasolution.smartprojectplanner.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
//
/**
 * Forretningslogik for projekter. Samler projekterne med deres delprojekter,
 * opgaver og delopgaver, så timerne kan beregnes i model-klasserne.
 */
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    public ProjectService(ProjectRepository projectRepository, TaskRepository taskRepository) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
    }

    /** Alle projekter med hele hierarkiet indlæst. */
    public List<Project> getAllProjects() {
        List<Project> projects = projectRepository.findAll();
        for (Project project : projects) {
            loadHierarchy(project);
        }
        return projects;
    }

    /** Returnerer ét projekt, eller null hvis det ikke findes. */
    public Project getProject(int projectId) {
        return projectRepository.findById(projectId);
    }

    /** Ét projekt med delprojekter, opgaver og delopgaver. Bruges på projektsiden. */
    public Project getProjectWithDetails(int projectId) {
        Project project = projectRepository.findById(projectId);
        if (project != null) {
            loadHierarchy(project);
        }
        return project;
    }

    /** US 1: Opret projekt. Kaster en fejl, hvis datoerne ikke giver mening. */
    public void createProject(Project project) {
        checkDates(project.getStartDate(), project.getEndDate());
        project.setStatus(Status.NOT_STARTED);
        projectRepository.save(project);
    }

    /** US 3: Opret delprojekt under et projekt. */
    public void createSubProject(SubProject subProject) {
        checkDates(subProject.getStartDate(), subProject.getEndDate());

        // Delprojektet skal ligge inden for projektets periode.
        Project project = projectRepository.findById(subProject.getProjectId());
        if (subProject.getStartDate().isBefore(project.getStartDate())
                || subProject.getEndDate().isAfter(project.getEndDate())) {
            throw new IllegalArgumentException("Delprojektet skal ligge inden for projektets periode ("
                    + project.getStartDate() + " til " + project.getEndDate() + ").");
        }
        projectRepository.saveSubProject(subProject);
    }

    // Slutdatoen må ikke ligge før startdatoen.
    private void checkDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Udfyld både start- og slutdato.");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Slutdatoen kan ikke ligge før startdatoen.");
        }
    }

    // Henter delprojekter, opgaver og delopgaver til projektet,
    // så projektet selv kan regne sine timer ud.
    private void loadHierarchy(Project project) {
        List<SubProject> subProjects = projectRepository.findSubProjectsByProjectId(project.getProjectId());
        for (SubProject subProject : subProjects) {
            List<Task> tasks = taskRepository.findBySubProjectId(subProject.getSubProjectId());
            for (Task task : tasks) {
                task.setSubTasks(taskRepository.findSubTasksByTaskId(task.getTaskId()));
            }
            subProject.setTasks(tasks);
        }
        project.setSubProjects(subProjects);
    }
}
