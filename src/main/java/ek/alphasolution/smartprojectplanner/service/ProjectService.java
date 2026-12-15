package ek.alphasolution.smartprojectplanner.service;

import ek.alphasolution.smartprojectplanner.model.Project;
import ek.alphasolution.smartprojectplanner.model.SubProject;
import ek.alphasolution.smartprojectplanner.model.Task;
import ek.alphasolution.smartprojectplanner.repository.ProjectRepository;
import ek.alphasolution.smartprojectplanner.repository.TaskRepository;
import org.springframework.stereotype.Service;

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
