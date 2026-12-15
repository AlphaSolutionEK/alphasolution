package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

/**
 * Håndterer dashboardet med dagligt timebehov for hvert projekt.
 */
@Controller
public class DashboardController {

    private final ProjectService projectService;

    public DashboardController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /** US 10: Vis hvor mange timer der skal arbejdes pr. dag for at nå hvert projekts deadline. */
    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        LocalDate today = LocalDate.now();
        model.addAttribute("today", today);
        model.addAttribute("overviews", projectService.getAllOverviews(today));
        return "dashboard";
    }
}
