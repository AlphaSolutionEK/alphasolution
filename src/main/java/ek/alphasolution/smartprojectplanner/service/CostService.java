package ek.alphasolution.smartprojectplanner.service;

import ek.alphasolution.smartprojectplanner.model.Assignment;
import ek.alphasolution.smartprojectplanner.model.Employee;
import ek.alphasolution.smartprojectplanner.model.Project;
import ek.alphasolution.smartprojectplanner.model.SubProject;
import ek.alphasolution.smartprojectplanner.model.Task;
import ek.alphasolution.smartprojectplanner.repository.AssignmentRepository;
import ek.alphasolution.smartprojectplanner.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * US 21: Beregner hvad et projekt koster.
 * Omkostfning = tildelte timer × medarbejderens timepris, lagt sammen for alle opgaver i projektet.
 */
@Service
public class CostService {

    private final AssignmentRepository assignmentRepository;
    private final EmployeeRepository employeeRepository;

    public CostService(AssignmentRepository assignmentRepository, EmployeeRepository employeeRepository) {
        this.assignmentRepository = assignmentRepository;
        this.employeeRepository = employeeRepository;
    }

    /** Projektets samlede omkostning i kr. */
    public double calculateProjectCost(Project project) {
        List<Assignment> assignments = new ArrayList<>();
        for (Task task : getAllTasks(project)) {
            assignments.addAll(assignmentRepository.findByTaskId(task.getTaskId()));
        }
        return calculateCost(assignments, employeeRepository.findAll());
    }

    /** Timer, som endnu ikke er tildelt nogen medarbejder. De er ikke regnet med i omkostningen. */
    public double calculateUnassignedHours(Project project) {
        double unassigned = 0;
        for (Task task : getAllTasks(project)) {
            double assigned = 0;
            for (Assignment assignment : assignmentRepository.findByTaskId(task.getTaskId())) {
                assigned += assignment.getAssignedHours();
            }
            if (task.getTotalHours() > assigned) {
                unassigned += task.getTotalHours() - assigned;
            }
        }
        return unassigned;
    }

    /**
     * Selve regnestykket: for hver tildeling ganges timerne med medarbejderens timepris.
     * Static og uden database, så den kan unit-testes (TC-19 og TC-20).
     */
    public static double calculateCost(List<Assignment> assignments, List<Employee> employees) {
        double cost = 0;
        for (Assignment assignment : assignments) {
            for (Employee employee : employees) {
                if (employee.getEmployeeId() == assignment.getEmployeeId()) {
                    cost += assignment.getAssignedHours() * employee.getHourlyRate();
                }
            }
        }
        return cost;
    }

    // Alle opgaver i projektet, på tværs af delprojekterne.
    private List<Task> getAllTasks(Project project) {
        List<Task> tasks = new ArrayList<>();
        for (SubProject subProject : project.getSubProjects()) {
            tasks.addAll(subProject.getTasks());
        }
        return tasks;
    }
}
