package ek.alphasolution.smartprojectplanner.config;

import ek.alphasolution.smartprojectplanner.model.Employee;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * US 19: "Dørmand", der kører før hver request når frem til en controller.
 * 1. Er man ikke logget ind, sendes man til login-siden.
 * 2. Almindelige medarbejdere må kun se og skifte status. Oprette, redigere, slette
 *    og administrere medarbejdere er forbeholdt projektledere og administratorer.
 */
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        Employee employee = (Employee) request.getSession().getAttribute("employee");

        if (employee == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false; // stop: requesten når ikke frem til controlleren
        }

        if (!employee.isManager() && isOnlyForManagers(request.getRequestURI())) {
            response.sendRedirect(request.getContextPath() + "/");
            return false;
        }

        return true; // alt i orden: requesten fortsætter til controlleren
    }

    // Sider, der opretter, redigerer eller sletter noget, eller administrerer medarbejdere.
    private boolean isOnlyForManagers(String path) {
        return path.startsWith("/employees")
                || path.contains("/assignments")
                || path.endsWith("/new")
                || path.endsWith("/edit")
                || path.endsWith("/save")
                || path.endsWith("/delete");
    }
}
