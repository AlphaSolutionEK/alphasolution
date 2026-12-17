package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.model.Employee;
import ek.alphasolution.smartprojectplanner.service.EmployeeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * US 19:, Log ind og log ud.
 * Den indloggede medarbejder gemmes i sessionen under navnet "employee".
 */
@Controller
public class LoginController {

    private final EmployeeService employeeService;

    public LoginController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /** Vis login-siden. */
    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    /** Tjek e-mail og adgangskode. Passer de, gemmes medarbejderen i sessionen. */
    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpSession session, Model model) {
        try {
            Employee employee = employeeService.login(email, password);
            session.setAttribute("employee", employee);
        } catch (IllegalArgumentException e) {
            model.addAttribute("email", email);
            model.addAttribute("error", e.getMessage());
            return "login";
        }
        return "redirect:/";
    }

    /** Log ud: sessionen slettes, så serveren glemmer hvem man er. */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
