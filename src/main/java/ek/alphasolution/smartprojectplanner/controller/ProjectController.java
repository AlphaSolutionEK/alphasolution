package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.model.Project;
import ek.alphasolution.smartprojectplanner.model.SubProject;
import ek.alphasolution.smartprojectplanner.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
//
/**
 * Håndterer siderne for projekter.
 */
@Controller
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /** US 2: Se projektoversigt. */
    @GetMapping({"/", "/projects"})
    public String showProjects(Model model) {
        model.addAttribute("projects", projectService.getAllProjects());
        return "projects";
    }

    /** Projektsiden: ét projekt med delprojekter, opgaver og delopgaver. */
    @GetMapping("/projects/{projectId}")
    public String showProject(@PathVariable int projectId, Model model) {
        Project project = projectService.getProjectWithDetails(projectId);
        if (project == null) {
            return "redirect:/";
        }
        model.addAttribute("project", project);
        return "project-details";
    }

    /** US 1: Vis formularen til at oprette et projekt. */
    @GetMapping("/projects/new")
    public String showCreateProjectForm(Model model) {
        model.addAttribute("project", new Project());
        return "project-form";
    }

    /** US 1: Gem det nye projekt. Er datoerne forkerte, vises formularen igen med en fejlbesked. */
    @PostMapping("/projects/new")
    public String createProject(@ModelAttribute Project project, Model model) {
        try {
            projectService.createProject(project);
        } catch (IllegalArgumentException e) {
            model.addAttribute("project", project);
            model.addAttribute("error", e.getMessage());
            return "project-form";
        }
        return "redirect:/";
    }

    /** US 3: Vis formularen til at oprette et delprojekt under projektet med det givne id. */
    @GetMapping("/projects/{projectId}/subprojects/new")
    public String showCreateSubProjectForm(@PathVariable int projectId, Model model) {
        Project project = projectService.getProject(projectId);
        if (project == null) {
            return "redirect:/";
        }
        SubProject subProject = new SubProject();
        subProject.setProjectId(projectId);
        model.addAttribute("project", project);
        model.addAttribute("subProject", subProject);
        return "subproject-form";
    }

    /** US 3: Gem det nye delprojekt. */
    @PostMapping("/projects/{projectId}/subprojects/new")
    public String createSubProject(@PathVariable int projectId, @ModelAttribute SubProject subProject, Model model) {
        subProject.setProjectId(projectId);
        try {
            projectService.createSubProject(subProject);
        } catch (IllegalArgumentException e) {
            model.addAttribute("project", projectService.getProject(projectId));
            model.addAttribute("subProject", subProject);
            model.addAttribute("error", e.getMessage());
            return "subproject-form";
        }
        return "redirect:/projects/" + projectId;
    }
}
