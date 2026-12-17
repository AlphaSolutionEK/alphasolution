package ek.alphasolution.smartprojectplanner.service;

import ek.alphasolution.smartprojectplanner.model.*;
import ek.alphasolution.smartprojectplanner.repository.AssignmentRepository;
import ek.alphasolution.smartprojectplanner.repository.EmployeeRepository;
import ek.alphasolution.smartprojectplanner.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Forretningslogik for projekter og delprojekter (opgaver og delopgaver ligger i TaskService).
 * Samler projekterne med hele hierarkiet, så timerne kan beregnes i model-klasserne,
 * validerer input og beregner dagligt timebehov og projektstatus til dashboardet.
 */
@Service
public class ProjectService {

    /** Over denne andel af kapaciteten regnes projektet som "i fare". */
    public static final double AT_RISK_THRESHOLD = 0.8;

    private final ProjectRepository projectRepository;
    private final TaskService taskService;
    private final AssignmentRepository assignmentRepository;
    private final EmployeeRepository employeeRepository;

    public ProjectService(ProjectRepository projectRepository, TaskService taskService,
                          AssignmentRepository assignmentRepository, EmployeeRepository employeeRepository) {
        this.projectRepository = projectRepository;
        this.taskService = taskService;
        this.assignmentRepository = assignmentRepository;
        this.employeeRepository = employeeRepository;
    }

    // ------------------------------------------------------------------
    // Projekter
    // ------------------------------------------------------------------

    /** Alle projekter med hele hierarkiet indlæst. */
    public List<Project> getAllProjects() {
        List<Project> projects = projectRepository.findAll();
        projects.forEach(this::loadHierarchy);
        return projects;
    }

    /** Ét projekt med hele hierarkiet. Kaster IllegalArgumentException, hvis det ikke findes. */
    public Project getProject(int projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Projektet findes ikke (id " + projectId + ")"));
        loadHierarchy(project);
        return project;
    }

    /** Gemmer et nyt projekt (id 0) eller opdaterer et eksisterende. Returnerer projektets id. */
    public int saveProject(Project project) {
        validateName(project.getName());
        validateDates(project.getStartDate(), project.getEndDate());
        if (project.getStatus() == null) {
            project.setStatus(Status.NOT_STARTED);
        }
        if (project.getProjectId() == 0) {
            return projectRepository.save(project);
        }
        projectRepository.update(project);
        return project.getProjectId();
    }

    public void deleteProject(int projectId) {
        projectRepository.deleteById(projectId);
    }

    private void loadHierarchy(Project project) {
        List<SubProject> subProjects = projectRepository.findSubProjectsByProjectId(project.getProjectId());
        for (SubProject subProject : subProjects) {
            loadTasks(subProject);
        }
        project.setSubProjects(subProjects);
    }

    /** Opgaverne hentes via TaskService, så al opgavelogik ligger ét sted. */
    private void loadTasks(SubProject subProject) {
        subProject.setTasks(taskService.getTasksForSubProject(subProject.getSubProjectId()));
    }

    // ------------------------------------------------------------------
    // Delprojekter
    // ------------------------------------------------------------------

    /** Ét delprojekt med opgaver og delopgaver indlæst. */
    public SubProject getSubProject(int subProjectId) {
        SubProject subProject = projectRepository.findSubProjectById(subProjectId)
                .orElseThrow(() -> new IllegalArgumentException("Delprojektet findes ikke (id " + subProjectId + ")"));
        loadTasks(subProject);
        return subProject;
    }

    public int saveSubProject(SubProject subProject) {
        validateName(subProject.getName());
        validateDates(subProject.getStartDate(), subProject.getEndDate());
        Project project = projectRepository.findById(subProject.getProjectId())
                .orElseThrow(() -> new IllegalArgumentException("Projektet findes ikke"));
        validateWithin(subProject.getStartDate(), subProject.getEndDate(),
                project.getStartDate(), project.getEndDate(), "projektets");
        if (subProject.getSubProjectId() == 0) {
            return projectRepository.saveSubProject(subProject);
        }
        projectRepository.updateSubProject(subProject);
        return subProject.getSubProjectId();
    }

    public void deleteSubProject(int subProjectId) {
        projectRepository.deleteSubProjectById(subProjectId);
    }

    // ------------------------------------------------------------------
    // Beregninger til dashboardet
    // ------------------------------------------------------------------

    public List<ProjectOverview> getAllOverviews(LocalDate today) {
        List<ProjectOverview> overviews = new ArrayList<>();
        for (Project project : getAllProjects()) {
            overviews.add(buildOverview(project, today));
        }
        return overviews;
    }

    public ProjectOverview getOverview(int projectId, LocalDate today) {
        return buildOverview(getProject(projectId), today);
    }

    /**
     * Dagligt timebehov = resterende timer / arbejdsdage til deadline.
     * Kapacitet = summen af daglig kapacitet for medarbejdere, der er tildelt en ufærdig opgave.
     */
    private ProjectOverview buildOverview(Project project, LocalDate today) {
        double remaining = project.getRemainingHours();
        int workdays = countWorkdays(today, project.getEndDate());
        double dailyNeeded = calculateDailyHoursNeeded(remaining, today, project.getEndDate());
        double capacity = calculateCapacity(project);
        ProjectHealth health = calculateHealth(remaining, dailyNeeded, capacity, today, project.getEndDate());
        return new ProjectOverview(project, dailyNeeded, capacity, workdays, health);
    }

    private double calculateCapacity(Project project) {
        Set<Integer> employeeIds = new HashSet<>();
        for (SubProject subProject : project.getSubProjects()) {
            for (Task task : subProject.getTasks()) {
                if (task.getRemainingHours() > 0) {
                    for (Assignment assignment : assignmentRepository.findByTaskId(task.getTaskId())) {
                        employeeIds.add(assignment.getEmployeeId());
                    }
                }
            }
        }
        double capacity = 0;
        for (Integer employeeId : employeeIds) {
            capacity += employeeRepository.findById(employeeId).map(Employee::getDailyCapacity).orElse(0.0);
        }
        return capacity;
    }

    /** Antal arbejdsdage (mandag-fredag) fra og med fromDate til og med toDate. 0 hvis toDate er før fromDate. */
    public static int countWorkdays(LocalDate fromDate, LocalDate toDate) {
        int workdays = 0;
        for (LocalDate date = fromDate; !date.isAfter(toDate); date = date.plusDays(1)) {
            if (date.getDayOfWeek() != DayOfWeek.SATURDAY && date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                workdays++;
            }
        }
        return workdays;
    }

    /** Timer pr. arbejdsdag for at nå deadline. Er der ingen arbejdsdage tilbage, skal alt laves nu. */
    public static double calculateDailyHoursNeeded(double remainingHours, LocalDate today, LocalDate deadline) {
        if (remainingHours <= 0) {
            return 0;
        }
        int workdays = countWorkdays(today, deadline);
        return workdays == 0 ? remainingHours : remainingHours / workdays;
    }

    /**
     * COMPLETED: intet tilbage. LATE: deadline overskredet eller behov over kapaciteten.
     * AT_RISK: behov over 80 % af kapaciteten. ON_TRACK: ellers.
     */
    public static ProjectHealth calculateHealth(double remainingHours, double dailyNeeded, double capacity,
                                                LocalDate today, LocalDate deadline) {
        if (remainingHours <= 0) {
            return ProjectHealth.COMPLETED;
        }
        if (today.isAfter(deadline) || dailyNeeded > capacity) {
            return ProjectHealth.LATE;
        }
        if (dailyNeeded > capacity * AT_RISK_THRESHOLD) {
            return ProjectHealth.AT_RISK;
        }
        return ProjectHealth.ON_TRACK;
    }

    // ------------------------------------------------------------------
    // Validering g
    // ------------------------------------------------------------------

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Navn skal udfyldes");
        }
    }

    private void validateDates(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start- og slutdato skal udfyldes");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Slutdatoen kan ikke ligge før startdatoen");
        }
    }

    private void validateWithin(LocalDate start, LocalDate end, LocalDate parentStart, LocalDate parentEnd, String parent) {
        if (start.isBefore(parentStart) || end.isAfter(parentEnd)) {
            throw new IllegalArgumentException("Datoerne skal ligge inden for " + parent + " periode ("
                    + parentStart + " til " + parentEnd + ")");
        }
    }
}