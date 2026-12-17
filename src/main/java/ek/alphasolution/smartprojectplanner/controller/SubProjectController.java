package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.model.SubProject;
import ek.alphasolution.smartprojectplanner.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Håndterer ,siderne for delprojekter.
 */
@Controller
public class SubProjectController {

    private final ProjectService projectService;

    public SubProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /** US 3: Vis en tom formular til et nyt delprojekt under projektet. */
    @GetMapping("/projects/{projectId}/subprojects/new")
    public String showCreateSubProjectForm(@PathVariable int projectId, Model model) {
        SubProject subProject = new SubProject();
        subProject.setProjectId(projectId);
        model.addAttribute("subProject", subProject);
        return "subproject-form";
    }

    /** US 6: Vis formularen udfyldt med et eksisterende delprojekt. */
    @GetMapping("/subprojects/{subProjectId}/edit")
    public String showEditSubProjectForm(@PathVariable int subProjectId, Model model) {
        model.addAttribute("subProject", projectService.getSubProject(subProjectId));
        return "subproject-form";
    }

    /** US 3 + US 6: Gem delprojektet. Id 0 = nyt, ellers opdateres det eksisterende. */
    @PostMapping("/subprojects/save")
    public String saveSubProject(@ModelAttribute SubProject subProject, Model model) {
        try {
            projectService.saveSubProject(subProject);
        } catch (IllegalArgumentException e) {
            model.addAttribute("subProject", subProject);
            model.addAttribute("error", e.getMessage());
            return "subproject-form";
        }
        return "redirect:/projects/" + subProject.getProjectId();
    }

    /** US 7: Slet delprojektet. Opgaver og delopgaver slettes med (ON DELETE CASCADE). */
    @PostMapping("/subprojects/{subProjectId}/delete")
    public String deleteSubProject(@PathVariable int subProjectId) {
        // Vi skal kende projektet, før delprojektet slettes, så vi kan gå tilbage til det
        int projectId = projectService.getSubProject(subProjectId).getProjectId();
        projectService.deleteSubProject(subProjectId);
        return "redirect:/projects/" + projectId;
    }
}
