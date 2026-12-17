package ek.alphasolution.smartprojectplanner.service;

import ek.alphasolution.smartprojectplanner.model.Project;
import ek.alphasolution.smartprojectplanner.repository.AssignmentRepository;
import ek.alphasolution.smartprojectplanner.repository.EmployeeRepository;
import ek.alphasolution.smartprojectplanner.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tester valideringen i ProjectService med Mockito.
 * ProjectRepository er "mocket": det er en falsk udgave, der ikke snakker med databasen.
 * Så kan vi teste ProjectService alene og tjekke, om den kalder repository'et eller ej. gg
 */
@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TaskService taskService;

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    private ProjectService projectService;

    @BeforeEach
    void setUp() {
        projectService = new ProjectService(projectRepository, taskService, assignmentRepository, employeeRepository);
    }

    @Test
    @DisplayName("TC-23: Slutdato før startdato giver en fejl, og projektet gemmes ikke")
    void endDateBeforeStartDateThrowsException() {
        Project project = createProject("Webshop", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> projectService.saveProject(project));

        assertEquals("Slutdatoen kan ikke ligge før startdatoen", exception.getMessage());
        verify(projectRepository, never()).save(any()); // intet blev gemt i databasen
    }

    @Test
    @DisplayName("TC-24: Et tomt navn giver en fejl, og projektet gemmes ikke")
    void emptyNameThrowsException() {
        Project project = createProject("   ", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 10));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> projectService.saveProject(project));

        assertEquals("Navn skal udfyldes", exception.getMessage());
        verify(projectRepository, never()).save(any());
    }

    @Test
    @DisplayName("TC-25: Et gyldigt projekt gemmes, og det nye id returneres")
    void validProjectIsSaved() {
        Project project = createProject("Webshop", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 10));
        // Vi bestemmer, hvad den falske database svarer: det nye projekt får id 7
        when(projectRepository.save(project)).thenReturn(7);

        int id = projectService.saveProject(project);

        assertEquals(7, id);
        verify(projectRepository).save(project); // gemt præcis én gang
    }

    private Project createProject(String name, LocalDate start, LocalDate end) {
        Project project = new Project();
        project.setName(name);
        project.setStartDate(start);
        project.setEndDate(end);
        return project;
    }
}
