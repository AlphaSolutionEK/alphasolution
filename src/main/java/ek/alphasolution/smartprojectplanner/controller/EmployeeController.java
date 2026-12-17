package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.model.Employee;
import ek.alphasolution.smartprojectplanner.model.Role;
import ek.alphasolution.smartprojectplanner.model.Skill;
import ek.alphasolution.smartprojectplanner.service.AssignmentService;
import ek.alphasolution.smartprojectplanner.service.EmployeeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Håndterer, siderne for medarbejdere.
 */
@Controller
public class EmployeeController {

    private final EmployeeService employeeService;
    private final AssignmentService assignmentService;

    public EmployeeController(EmployeeService employeeService, AssignmentService assignmentService) {
        this.employeeService = employeeService;
        this.assignmentService = assignmentService;
    }

    /** US 12: Liste over alle medarbejdere med deres arbejdsbelastning fra i dag. */
    @GetMapping("/employees")
    public String showEmployees(Model model) {
        model.addAttribute("workloads", assignmentService.getAllWorkloads(LocalDate.now()));
        return "employees";
    }

    /** US 20: Vis en tom formular til en ny medarbejder. */
    @GetMapping("/employees/new")
    public String showCreateEmployeeForm(Model model) {
        Employee employee = new Employee();
        employee.setRole(Role.EMPLOYEE); // nye medarbejdere starter som almindelig medarbejder
        return showForm(employee, new ArrayList<>(), null, model);
    }

    /** US 20: Vis formularen udfyldt med en eksisterende medarbejder. */
    @GetMapping("/employees/{employeeId}/edit")
    public String showEditEmployeeForm(@PathVariable int employeeId, Model model) {
        Employee employee = employeeService.getEmployee(employeeId);

        // Find id'erne på medarbejderens kompetencer, så de er krydset af i formularen
        List<Integer> selectedSkillIds = new ArrayList<>();
        for (Skill skill : employee.getSkills()) {
            selectedSkillIds.add(skill.getSkillId());
        }
        return showForm(employee, selectedSkillIds, null, model);
    }

    /**
     * US 20 + US 13: Gem medarbejderen og de valgte kompetencer.
     * skillIds er de afkrydsede kompetencer. Er ingen krydset af, er listen null.
     */
    @PostMapping("/employees/save")
    public String saveEmployee(@ModelAttribute Employee employee,
                               @RequestParam(required = false) List<Integer> skillIds, Model model) {
        if (skillIds == null) {
            skillIds = new ArrayList<>();
        }
        try {
            employeeService.saveEmployee(employee, skillIds);
        } catch (IllegalArgumentException e) {
            return showForm(employee, skillIds, e.getMessage(), model);
        }
        return "redirect:/employees";
    }

    /** US 20: Slet medarbejderen. Tildelinger og kompetencer slettes med (ON DELETE CASCADE). */
    @PostMapping("/employees/{employeeId}/delete")
    public String deleteEmployee(@PathVariable int employeeId) {
        employeeService.deleteEmployee(employeeId);
        return "redirect:/employees";
    }

    // Fælles for "opret", "rediger" og "fejl": læg det formularen skal bruge i modellen.
    private String showForm(Employee employee, List<Integer> selectedSkillIds, String error, Model model) {
        model.addAttribute("employee", employee);
        model.addAttribute("skills", employeeService.getAllSkills());
        model.addAttribute("roles", Role.values());
        model.addAttribute("selectedSkillIds", selectedSkillIds);
        model.addAttribute("error", error);
        return "employee-form";
    }
}
