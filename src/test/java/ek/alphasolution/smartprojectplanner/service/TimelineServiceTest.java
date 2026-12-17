package ek.alphasolution.smartprojectplanner.service;

import ek.alphasolution.smartprojectplanner.model.Project;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests af tidslinjen (US 16).
 * Testprojektet varer 10 dage: 1/12-2026 til 10/12-2026.
 */
class TimelineServiceTest {

    private final TimelineService timelineService = new TimelineService();

    private Project createProject() {
        Project project = new Project();
        project.setStartDate(LocalDate.of(2026, 12, 1));
        project.setEndDate(LocalDate.of(2026, 12, 10));
        return project;
    }

    @Test
    @DisplayName("TC-17: En dato 2 dage inde i et projekt på 10 dage ligger 20 % inde på tidslinjen")
    void dateIsPlacedInPercentOfProject() {
        Project project = createProject();

        double percent = TimelineService.percentOfProject(project, project.getStartDate(), LocalDate.of(2026, 12, 3));

        assertEquals(20.0, percent);
    }

    @Test
    @DisplayName("TC-18: I dag uden for projektets periode vises ikke på tidslinjen")
    void todayOutsideProjectIsNotShown() {
        Project project = createProject();

        double percent = timelineService.todayPercent(project, LocalDate.of(2026, 12, 20));

        assertEquals(-1, percent);
    }
}
