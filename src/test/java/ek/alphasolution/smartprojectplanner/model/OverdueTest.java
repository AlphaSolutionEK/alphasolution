package ek.alphasolution.smartprojectplanner.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests af US 17: Identificer forsinkelser.
 * "I dag" er fastsat til 16/12-2026, så testene giver samme resultat hver dag.
 */
class OverdueTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 16);

    @Test
    @DisplayName("TC-13: Opgave med slutdato i går og timer tilbage er forsinket")
    void unfinishedTaskAfterEndDateIsOverdue() {
        Task task = createTask(LocalDate.of(2026, 12, 15), Status.IN_PROGRESS);

        assertTrue(task.isOverdue(TODAY));
    }

    @Test
    @DisplayName("TC-14: Færdig opgave er ikke forsinket, selvom slutdatoen er passeret")
    void doneTaskIsNotOverdue() {
        Task task = createTask(LocalDate.of(2026, 12, 15), Status.DONE);

        assertFalse(task.isOverdue(TODAY));
    }

    @Test
    @DisplayName("TC-15: Opgave med slutdato i dag er ikke forsinket endnu")
    void taskEndingTodayIsNotOverdue() {
        Task task = createTask(TODAY, Status.IN_PROGRESS);

        assertFalse(task.isOverdue(TODAY));
    }

    @Test
    @DisplayName("TC-16: Projektet tæller kun de forsinkede opgaver")
    void projectCountsOnlyOverdueTasks() {
        // Arrange: én forsinket, én færdig og én der først slutter i morgen
        List<Task> tasks = new ArrayList<>();
        tasks.add(createTask(LocalDate.of(2026, 12, 15), Status.IN_PROGRESS));
        tasks.add(createTask(LocalDate.of(2026, 12, 15), Status.DONE));
        tasks.add(createTask(LocalDate.of(2026, 12, 17), Status.NOT_STARTED));

        SubProject subProject = new SubProject();
        subProject.setTasks(tasks);
        Project project = new Project();
        List<SubProject> subProjects = new ArrayList<>();
        subProjects.add(subProject);
        project.setSubProjects(subProjects);

        // Act + Assert
        assertEquals(1, project.countOverdueTasks(TODAY));
    }

    // Opgave på 10 timer med den givne slutdato og status.
    private Task createTask(LocalDate endDate, Status status) {
        Task task = new Task();
        task.setEstimatedHours(10.0);
        task.setStartDate(LocalDate.of(2026, 12, 1));
        task.setEndDate(endDate);
        task.setStatus(status);
        return task;
    }
}
