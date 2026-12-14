package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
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
}
