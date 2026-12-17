package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.model.Assignment;
import ek.alphasolution.smartprojectplanner.model.Employee;
import ek.alphasolution.smartprojectplanner.model.Project;
import ek.alphasolution.smartprojectplanner.model.ProjectOverview;
import ek.alphasolution.smartprojectplanner.model.SubProject;
import ek.alphasolution.smartprojectplanner.model.Task;
import ek.alphasolution.smartprojectplanner.service.AssignmentService;
import ek.alphasolution.smartprojectplanner.service.CostService;
import ek.alphasolution.smartprojectplanner.service.EmployeeService;
import ek.alphasolution.smartprojectplanner.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * US 22:, Generer en projektrapport, der samler alt om ét projekt på én side.
 * Rapporten kan printes eller gemmes som PDF fra browseren.
 */
@Controller
public class ReportController {

    private final ProjectService projectService;
    private final CostService costService;
    private final AssignmentService assignmentService;
    private final EmployeeService employeeService;

    public ReportController(ProjectService projectService, CostService costService,
                            AssignmentService assignmentService, EmployeeService employeeService) {
        this.projectService = projectService;
        this.costService = costService;
        this.assignmentService = assignmentService;
        this.employeeService = employeeService;
    }

    @GetMapping("/projects/{projectId}/report")
    public String showReport(@PathVariable int projectId, Model model) {
        LocalDate today = LocalDate.now();
        // Overview indeholder projektet med hele hierarkiet + dagligt timebehov og status (US 10 og 14)
        ProjectOverview overview = projectService.getOverview(projectId, today);
        Project project = overview.getProject();

        model.addAttribute("today", today);
        model.addAttribute("overview", overview);
        model.addAttribute("project", project);
        model.addAttribute("projectCost", costService.calculateProjectCost(project));
        model.addAttribute("unassignedHours", costService.calculateUnassignedHours(project));
        model.addAttribute("taskEmployees", findEmployeesOnTasks(project));
        return "project-report";
    }

    /**
     * For hver opgave: en liste med tekster som "Thomas Jensen (6.0 timer)".
     * Kortet slår listen op ud fra opgavens id.
     */
    private Map<Integer, List<String>> findEmployeesOnTasks(Project project) {
        // Slå medarbejdernes navne op ud fra deres id
        Map<Integer, String> employeeNames = new HashMap<>();
        for (Employee employee : employeeService.getAllEmployees()) {
            employeeNames.put(employee.getEmployeeId(), employee.getName());
        }

        Map<Integer, List<String>> taskEmployees = new HashMap<>();
        for (SubProject subProject : project.getSubProjects()) {
            for (Task task : subProject.getTasks()) {
                List<String> names = new ArrayList<>();
                for (Assignment assignment : assignmentService.getAssignmentsForTask(task.getTaskId())) {
                    names.add(employeeNames.get(assignment.getEmployeeId())
                            + " (" + assignment.getAssignedHours() + " timer)");
                }
                taskEmployees.put(task.getTaskId(), names);
            }
        }
        return taskEmployees;
    }
}
