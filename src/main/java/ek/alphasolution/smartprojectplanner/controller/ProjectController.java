package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.model.Project;
import ek.alphasolution.smartprojectplanner.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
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
}
