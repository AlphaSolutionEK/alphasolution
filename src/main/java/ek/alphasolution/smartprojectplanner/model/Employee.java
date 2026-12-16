package ek.alphasolution.smartprojectplanner.model;

import java.util.ArrayList;
import java.util.List;

/**
 * En medarbejder, som også er bruger af systemet.
 */
public class Employee {

    private int employeeId;
    private String name;
    private String email;
    private String password;
    private Role role;
    private double dailyCapacity = 7.4; // timer pr. arbejdsdag (37 timer / 5 dage).okg
    private List<Skill> skills = new ArrayList<>();

    public Employee() {
    }

    public Employee(int employeeId, String name, String email, String password, Role role) {
        this.employeeId = employeeId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isProjectManager() {
        return role == Role.PROJECT_MANAGER;
    }

    /** US 19: Projektledere og administratorer må oprette, redigere og slette. */
    public boolean isManager() {
        return isAdmin() || isProjectManager();
    }


    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public double getDailyCapacity() { return dailyCapacity; }
    public void setDailyCapacity(double dailyCapacity) { this.dailyCapacity = dailyCapacity; }

    public List<Skill> getSkills() { return skills; }
    public void setSkills(List<Skill> skills) { this.skills = skills; }
}

