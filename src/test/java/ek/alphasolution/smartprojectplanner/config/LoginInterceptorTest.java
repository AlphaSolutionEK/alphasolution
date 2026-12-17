package ek.alphasolution.smartprojectplanner.config;

import ek.alphasolution.smartprojectplanner.controller.ProjectController;
import ek.alphasolution.smartprojectplanner.model.Employee;
import ek.alphasolution.smartprojectplanner.model.Role;
import ek.alphasolution.smartprojectplanner.service.CostService;
import ek.alphasolution.smartprojectplanner.service.ProjectService;
import ek.alphasolution.smartprojectplanner.service.TimelineService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tester login-tjekket (US 19) med MockMvc.
 * MockMvc sender en "falsk" request ind i programmet uden at starte en rigtig server.
 * @WebMvcTest starter kun web-laget (ProjectController + WebConfig/LoginInterceptor),
 * så der bruges ingen database. alright
 */
@WebMvcTest(ProjectController.class)
class LoginInterceptorTest {

    @Autowired
    private MockMvc mockMvc;

    // Controllerens services erstattes af mocks, så vi ikke skal bruge databasen.
    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private TimelineService timelineService;

    @MockitoBean
    private CostService costService;

    @Test
    @DisplayName("TC-21: En bruger uden login bliver sendt til /login")
    void userWithoutLoginIsRedirectedToLogin() throws Exception {
        // Ingen session med "employee" = ikke logget ind
        mockMvc.perform(get("/projects"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("TC-22: En almindelig medarbejder bliver sendt væk fra /projects/new")
    void employeeCannotOpenCreateProjectPage() throws Exception {
        // Arrange: en session, hvor en almindelig medarbejder er logget ind
        Employee employee = new Employee();
        employee.setRole(Role.EMPLOYEE);
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("employee", employee);

        // Act + Assert: medarbejderen sendes til forsiden i stedet for formularen
        mockMvc.perform(get("/projects/new").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }
}
