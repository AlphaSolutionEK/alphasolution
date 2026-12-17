package ek.alphasolution.smartprojectplanner.service;

import ek.alphasolution.smartprojectplanner.model.*;
import ek.alphasolution.smartprojectplanner.repository.AssignmentRepository;
import ek.alphasolution.smartprojectplanner.repository.EmployeeRepository;
import ek.alphasolution.smartprojectplanner.repository.ProjectRepository;
import ek.alphasolution.smartprojectplanner.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Tildeling af medarbejdere til opgaver og beregning af arbejdsbelastning pr. medarbejder.
 */
@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final TaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;
    private final ProjectRepository projectRepository;

    public AssignmentService(AssignmentRepository assignmentRepository, TaskRepository taskRepository,
                             EmployeeRepository employeeRepository, ProjectRepository projectRepository) {
        this.assignmentRepository = assignmentRepository;
        this.taskRepository = taskRepository;
        this.employeeRepository = employeeRepository;
        this.projectRepository = projectRepository;
    }

    public List<Assignment> getAssignmentsForTask(int taskId) {
        return assignmentRepository.findByTaskId(taskId);
    }

    /**
     * US 18: Alle opgaver, medarbejderen er tildelt, med projektnavn og tildelte timer.
     * Vej gennem databasen: tildeling → opgave → delprojekt → projekt.
     */
    public List<EmployeeTask> getTasksForEmployee(int employeeId) {
        List<EmployeeTask> result = new ArrayList<>();
        for (Assignment assignment : assignmentRepository.findByEmployeeId(employeeId)) {
            Task task = taskRepository.findById(assignment.getTaskId()).orElse(null);
            if (task == null) {
                continue; // opgaven er slettet
            }
            task.setSubTasks(taskRepository.findSubTasksByTaskId(task.getTaskId()));

            SubProject subProject = projectRepository.findSubProjectById(task.getSubProjectId()).orElse(null);
            if (subProject == null) {
                continue;
            }
            Project project = projectRepository.findById(subProject.getProjectId()).orElse(null);
            if (project == null) {
                continue;
            }
            result.add(new EmployeeTask(task, project.getProjectId(), project.getName(), assignment.getAssignedHours()));
        }
        return result;
    }

    /**
     * Tildeler (eller opdaterer) en medarbejder på en opgave.
     * De tildelte timer må tilsammen ikke overstige opgavens samlede timer.
     */
    public void assign(int taskId, int employeeId, double hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Tildelte timer skal være større end 0");
        }
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Opgaven findes ikke"));
        task.setSubTasks(taskRepository.findSubTasksByTaskId(taskId));
        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Medarbejderen findes ikke"));

        double otherAssigned = assignmentRepository.findByTaskId(taskId).stream()
                .filter(a -> a.getEmployeeId() != employeeId)
                .mapToDouble(Assignment::getAssignedHours)
                .sum();
        double total = task.getTotalHours();
        if (total > 0 && otherAssigned + hours > total) {
            throw new IllegalArgumentException("Der kan højst tildeles " + (total - otherAssigned)
                    + " timer på opgaven (" + total + " timer i alt)");
        }
        assignmentRepository.save(new Assignment(taskId, employeeId, hours));
    }

    public void unassign(int taskId, int employeeId) {
        assignmentRepository.delete(taskId, employeeId);
    }

    /** Belastning for alle medarbejdere. */
    public List<EmployeeWorkload> getAllWorkloads(LocalDate today) {
        List<EmployeeWorkload> result = new ArrayList<>();
        for (Employee employee : employeeRepository.findAll()) {
            result.add(getWorkload(employee, today));
        }
        return result;
    }

    /**
     * For hver tildeling på en ufærdig opgave fordeles medarbejderens andel af opgavens
     * resterende ftimer på arbejdsdagene frem til opgavens slutdato.
     */
    public EmployeeWorkload getWorkload(Employee employee, LocalDate today) {
        double remainingTotal = 0;
        double dailyNeeded = 0;
        for (Assignment assignment : assignmentRepository.findByEmployeeId(employee.getEmployeeId())) {
            Task task = taskRepository.findById(assignment.getTaskId()).orElse(null);
            if (task == null || task.getStatus() == Status.DONE) {
                continue;
            }
            task.setSubTasks(taskRepository.findSubTasksByTaskId(task.getTaskId()));
            double taskTotal = task.getTotalHours();
            double share = taskTotal > 0
                    ? assignment.getAssignedHours() * (task.getRemainingHours() / taskTotal)
                    : assignment.getAssignedHours();
            LocalDate from = today.isBefore(task.getStartDate()) ? task.getStartDate() : today;
            remainingTotal += share;
            dailyNeeded += ProjectService.calculateDailyHoursNeeded(share, from, task.getEndDate());
        }
        return new EmployeeWorkload(employee, remainingTotal, dailyNeeded);
    }
}
