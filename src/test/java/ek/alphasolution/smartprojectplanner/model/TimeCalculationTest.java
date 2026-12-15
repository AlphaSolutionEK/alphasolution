package ek.alphasolution.smartprojectplanner.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests af timeberegningen (US 9: Beregn samlet tidsforbrug).
 * Test-id'erne svarer til testtabellen i rapporten.
 * Testene bruger kun model-klasserne, så de kører uden database.
 */
class TimeCalculationTest {

    @Test
    @DisplayName("TC-01: Projekt med opgaver på 10 og 20 timer giver 30 timer")
    void projectWithTwoTasksSumsTheHours() {
        // Arrange: et projekt med ét delprojekt og to opgaver
        Project project = createProject(createTask(10), createTask(20));

        // Act
        double totalHours = project.getTotalHours();

        // Assert
        assertEquals(30, totalHours);
    }

    @Test
    @DisplayName("TC-02: Projekt uden opgaver giver 0 timer")
    void projectWithoutTasksHasZeroHours() {
        // Arrange: et projekt med ét delprojekt, men ingen opgaver
        Project project = createProject();

        // Act
        double totalHours = project.getTotalHours();

        // Assert
        assertEquals(0, totalHours);
    }

    @Test
    @DisplayName("TC-03: Når en opgave ændres fra 10 til 15 timer, opdateres det samlede tidsforbrug")
    void changingTaskHoursUpdatesTheTotal() {
        // Arrange: et projekt med én opgave på 10 timer
        Task task = createTask(10);
        Project project = createProject(task);
        assertEquals(10, project.getTotalHours());

        // Act: opgaven ændres til 15 timer
        task.setEstimatedHours(15.0);

        // Assert
        assertEquals(15, project.getTotalHours());
    }

    @Test
    @DisplayName("TC-04: Opgave med delopgaver - timerne tælles ikke dobbelt")
    void subTaskHoursAreNotCountedTwice() {
        // Arrange: en opgave på 10 timer, delt op i delopgaver på 3 + 5 + 2 timer
        Task task = createTask(10);
        List<SubTask> subTasks = new ArrayList<>();
        subTasks.add(createSubTask(3));
        subTasks.add(createSubTask(5));
        subTasks.add(createSubTask(2));
        task.setSubTasks(subTasks);
        Project project = createProject(task);

        // Act
        double totalHours = project.getTotalHours();

        // Assert: 10 timer (summen af delopgaverne), ikke 10 + 10 = 20
        assertEquals(10, totalHours);
    }

    @Test
    @DisplayName("Færdige opgaver tæller ikke med i timer tilbage (US 15)")
    void doneTasksAreNotCountedInRemainingHours() {
        // Arrange: to opgaver på 10 og 20 timer, hvor den første er færdig
        Task doneTask = createTask(10);
        doneTask.setStatus(Status.DONE);
        Project project = createProject(doneTask, createTask(20));

        // Act + Assert
        assertEquals(30, project.getTotalHours());
        assertEquals(20, project.getRemainingHours());
        assertEquals(33, project.getProgressPercent());
    }

    // ------------------------------------------------------------------
    // Hjælpemetoder, så testene bliver korte og lette at læse
    // ------------------------------------------------------------------

    private Task createTask(double estimatedHours) {
        Task task = new Task();
        task.setEstimatedHours(estimatedHours);
        return task;
    }

    private SubTask createSubTask(double estimatedHours) {
        SubTask subTask = new SubTask();
        subTask.setEstimatedHours(estimatedHours);
        subTask.setStatus(Status.NOT_STARTED);
        return subTask;
    }

    // Laver et projekt med ét delprojekt, som indeholder de givne opgaver.
    private Project createProject(Task... tasks) {
        SubProject subProject = new SubProject();
        List<Task> taskList = new ArrayList<>();
        for (Task task : tasks) {
            taskList.add(task);
        }
        subProject.setTasks(taskList);

        Project project = new Project();
        List<SubProject> subProjects = new ArrayList<>();
        subProjects.add(subProject);
        project.setSubProjects(subProjects);
        return project;
    }
}
