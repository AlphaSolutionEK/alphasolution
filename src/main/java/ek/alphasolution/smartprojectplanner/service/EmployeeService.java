package ek.alphasolution.smartprojectplanner.service;

import ek.alphasolution.smartprojectplanner.model.Employee;
import ek.alphasolution.smartprojectplanner.model.Role;
import ek.alphasolution.smartprojectplanner.model.Skill;
import ek.alphasolution.smartprojectplanner.repository.EmployeeRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Forretningslogik for medarbejdere og deres kompetencer..
 */
@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getEmployee(int employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Medarbejderen findes ikke (id " + employeeId + ")"));
    }

    public List<Skill> getAllSkills() {
        return employeeRepository.findAllSkills();
    }

    /**
     * Gemmer en ny (id 0) eller eksisterende medarbejder og sætter kompetencerne
     * til præcis dem, der er valgt i formularen.
     */
    public int saveEmployee(Employee employee, List<Integer> skillIds) {
        if (employee.getRole() == null) {
            employee.setRole(Role.EMPLOYEE);
        }
        // US 19: Er adgangskoden tom, beholdes den gamle ved redigering. En ny medarbejder skal have en.
        if (employee.getPassword() == null || employee.getPassword().isBlank()) {
            if (employee.getEmployeeId() == 0) {
                throw new IllegalArgumentException("Adgangskode skal udfyldes");
            }
            employee.setPassword(getEmployee(employee.getEmployeeId()).getPassword());
        }
        if (employee.getHourlyRate() < 0) {
            throw new IllegalArgumentException("Timeprisen kan ikke være negativ");
        }
        validate(employee);
        int id;
        try {
            if (employee.getEmployeeId() == 0) {
                id = employeeRepository.save(employee);
            } else {
                employeeRepository.update(employee);
                id = employee.getEmployeeId();
            }
        } catch (DuplicateKeyException e) {
            // email er UNIQUE i databasen
            throw new IllegalArgumentException("E-mailen er allerede i brug");
        }
        updateSkills(id, skillIds == null ? List.of() : skillIds);
        return id;
    }

    /**
     * US 19: Log ind. Returnerer medarbejderen, hvis e-mail og adgangskode passer.
     * Samme fejlbesked i begge tilfælde, så man ikke kan gætte hvilke e-mails der findes.
     */
    public Employee login(String email, String password) {
        Employee employee = employeeRepository.findByEmail(email);
        if (employee == null || !employee.getPassword().equals(password)) {
            throw new IllegalArgumentException("Forkert e-mail eller adgangskode");
        }
        return employee;
    }

    public void deleteEmployee(int employeeId) {
        employeeRepository.deleteById(employeeId);
    }

    private void updateSkills(int employeeId, List<Integer> wanted) {
        for (Skill skill : employeeRepository.findSkillsByEmployeeId(employeeId)) {
            if (!wanted.contains(skill.getSkillId())) {
                employeeRepository.removeSkill(employeeId, skill.getSkillId());
            }
        }
        for (Integer skillId : wanted) {
            employeeRepository.addSkill(employeeId, skillId); // INSERT IGNORE: dubletter ignoreres
        }
    }

    private void validate(Employee employee) {
        if (employee.getName() == null || employee.getName().isBlank()) {
            throw new IllegalArgumentException("Navn skal udfyldes");
        }
        if (employee.getEmail() == null || !employee.getEmail().contains("@")) {
            throw new IllegalArgumentException("Ugyldig e-mail");
        }
        if (employee.getDailyCapacity() <= 0 || employee.getDailyCapacity() > 24) {
            throw new IllegalArgumentException("Daglig kapacitet skal være mellem 0 og 24 timer");
        }
    }
}
