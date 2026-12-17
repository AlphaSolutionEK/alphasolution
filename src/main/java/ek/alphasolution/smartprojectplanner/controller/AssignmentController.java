package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.model.Assignment;
import ek.alphasolution.smartprojectplanner.model.Employee;
import ek.alphasolution.smartprojectplanner.model.Task;
import ek.alphasolution.smartprojectplanner.service.AssignmentService;
import ek.alphasolution.smartprojectplanner.service.EmployeeService;
import ek.alphasolution.smartprojectplanner.service.ProjectService;
import ek.alphasolution.smartprojectplanner.service.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Håndterer tildeling af medarbejdere til opgaver (US 11).
 */
@Controller
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final EmployeeService employeeService;
    private final TaskService taskService;
    private final ProjectService projectService;

    public AssignmentController(AssignmentService assignmentService, EmployeeService employeeService,
                                TaskService taskService, ProjectService projectService) {
        this.assignmentService = assignmentService;
        this.employeeService = employeeService;
        this.taskService = taskService;
        this.projectService = projectService;
    }


    /** US 11: Vis hvem der er tildelt opgaven-, og en formular til at tildele flere. */
    @GetMapping("/tasks/{taskId}/assignments")
    public String showAssignments(@PathVariable int taskId, Model model) {
        return showPage(taskId, null, model);
    }

    /** US 11: Tildel en medarbejder et antal timer på opgaven. Er medarbejderen allerede på, opdateres timerne. */
    @PostMapping("/tasks/{taskId}/assignments")
    public String assignEmployee(@PathVariable int taskId, @RequestParam int employeeId,
                                 @RequestParam double hours, Model model) {
        try {
            assignmentService.assign(taskId, employeeId, hours);
        } catch (IllegalArgumentException e) {
            return showPage(taskId, e.getMessage(), model);
        }
        return "redirect:/tasks/" + taskId + "/assignments";
    }

    /** US 11: Fjern en medarbejder fra opgaven. */
    @PostMapping("/tasks/{taskId}/assignments/{employeeId}/delete")
    public String unassignEmployee(@PathVariable int taskId, @PathVariable int employeeId) {
        assignmentService.unassign(taskId, employeeId);
        return "redirect:/tasks/" + taskId + "/assignments";
    }

    // Lægger alt det, siden skal bruge, i modellen.
    private String showPage(int taskId, String error, Model model) {
        Task task = taskService.getTask(taskId);
        List<Employee> employees = employeeService.getAllEmployees();

        // En tildeling kender kun medarbejderens id. Kortet slår navnet op ud fra id'et.
        Map<Integer, String> employeeNames = new HashMap<>();
        for (Employee employee : employees) {
            employeeNames.put(employee.getEmployeeId(), employee.getName());
        }

        // Læg de tildelte timer sammen, så siden kan vise hvor mange timer der er ledige
        List<Assignment> assignments = assignmentService.getAssignmentsForTask(taskId);
        double assignedHours = 0;
        for (Assignment assignment : assignments) {
            assignedHours += assignment.getAssignedHours();
        }

        model.addAttribute("task", task);
        model.addAttribute("projectId", projectService.getSubProject(task.getSubProjectId()).getProjectId());
        model.addAttribute("assignments", assignments);
        model.addAttribute("assignedHours", assignedHours);
        model.addAttribute("freeHours", task.getTotalHours() - assignedHours);
        model.addAttribute("employees", employees);
        model.addAttribute("employeeNames", employeeNames);
        model.addAttribute("error", error);
        return "task-assignments";
    }
}
