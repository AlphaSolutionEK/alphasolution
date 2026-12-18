package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.model.ProjectOverview;
import ek.alphasolution.smartprojectplanner.service.CostService;
import ek.alphasolution.smartprojectplanner.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Håndterer dashboardet, med dagligt timebehov for hvert projekt.
 * ggg
 */
@Controller
public class DashboardController {

    private final ProjectService projectService;
    private final CostService costService;

    public DashboardController(ProjectService projectService, CostService costService) {
        this.projectService = projectService;
        this.costService = costService;
    }

    /** US 10: Vis hvor mange timer der skal arbejdes pr. dag for at nå hvert projekts deadline. */
    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        LocalDate today = LocalDate.now();
        List<ProjectOverview> overviews = projectService.getAllOverviews(today);

        // US 21: Omkostning for hvert projekt. Kortet slår omkostningen op ud fra projektets id.
        Map<Integer, Double> projectCosts = new HashMap<>();
        for (ProjectOverview overview : overviews) {
            projectCosts.put(overview.getProject().getProjectId(), costService.calculateProjectCost(overview.getProject()));
        }

        model.addAttribute("today", today);
        model.addAttribute("overviews", overviews);
        model.addAttribute("projectCosts", projectCosts);
        return "dashboard";
    }
}
