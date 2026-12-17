package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.model.Project;
import ek.alphasolution.smartprojectplanner.model.Status;
import ek.alphasolution.smartprojectplanner.service.CostService;
import ek.alphasolution.smartprojectplanner.service.ProjectService;
import ek.alphasolution.smartprojectplanner.service.TimelineService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;
//
/**
 * Håndterer siderne, for projekter.
 */
@Controller
public class ProjectController {

    private final ProjectService projectService;
    private final TimelineService timelineService;
    private final CostService costService;

    public ProjectController(ProjectService projectService, TimelineService timelineService, CostService costService) {
        this.projectService = projectService;
        this.timelineService = timelineService;
        this.costService = costService;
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
        Project project = projectService.getProject(projectId);
        model.addAttribute("project", project);
        // Mulighederne i status-dropdownen: Ikke startet, I gang, Færdig (US 15)
        model.addAttribute("statuses", Status.values());
        // Dagens dato bruges til at finde forsinkede opgaver (US 17) og til tidslinjen (US 16)
        LocalDate today = LocalDate.now();
        model.addAttribute("today", today);
        // US 16: Bjælkerne i tidslinjen og hvor "i dag" ligger
        model.addAttribute("timeline", timelineService.buildTimeline(project, today));
        model.addAttribute("todayPercent", timelineService.todayPercent(project, today));
        // US 21: Hvad projektet koster, og hvor mange timer der ikke er tildelt nogen endnu
        model.addAttribute("projectCost", costService.calculateProjectCost(project));
        model.addAttribute("unassignedHours", costService.calculateUnassignedHours(project));
        return "project-details";
    }

    /** US 1: Vis en tom formular til et nyt projekt. */
    @GetMapping("/projects/new")
    public String showCreateProjectForm(Model model) {
        model.addAttribute("project", new Project());
        return "project-form";
    }

    /** US 6: Vis formularen udfyldt med et eksisterende projekt. */
    @GetMapping("/projects/{projectId}/edit")
    public String showEditProjectForm(@PathVariable int projectId, Model model) {
        model.addAttribute("project", projectService.getProject(projectId));
        return "project-form";
    }

    /** US 1 + US 6: Gem projektet. Id 0 = nyt projekt, ellers opdateres det eksisterende. */
    @PostMapping("/projects/save")
    public String saveProject(@ModelAttribute Project project, Model model) {
        int projectId;
        try {
            projectId = projectService.saveProject(project);
        } catch (IllegalArgumentException e) {
            model.addAttribute("project", project);
            model.addAttribute("error", e.getMessage());
            return "project-form";
        }
        return "redirect:/projects/" + projectId;
    }

    /** US 7: Slet projektet. Delprojekter, opgaver og delopgaver slettes med (ON DELETE CASCADE). */
    @PostMapping("/projects/{projectId}/delete")
    public String deleteProject(@PathVariable int projectId) {
        projectService.deleteProject(projectId);
        return "redirect:/";
    }
}
