package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.model.Employee;
import ek.alphasolution.smartprojectplanner.model.Status;
import ek.alphasolution.smartprojectplanner.service.AssignmentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

/**
 * US 18:, Den indloggede medarbejder ser sine egne opgaver.
 */
@Controller
public class MyTasksController {

    private final AssignmentService assignmentService;

    public MyTasksController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping("/my-tasks")
    public String showMyTasks(HttpSession session, Model model) {
        // LoginInterceptor har allerede tjekket, at man er logget ind, så employee er aldrig null her
        Employee employee = (Employee) session.getAttribute("employee");
        model.addAttribute("employeeTasks", assignmentService.getTasksForEmployee(employee.getEmployeeId()));
        model.addAttribute("statuses", Status.values());
        model.addAttribute("today", LocalDate.now()); // til at vise forsinkede opgaver (US 17)
        return "my-tasks";
    }
}
