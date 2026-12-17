package ek.alphasolution.smartprojectplanner.service;

import ek.alphasolution.smartprojectplanner.model.Assignment;
import ek.alphasolution.smartprojectplanner.model.Employee;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests af omkostningsberegningen (US 21).
 */
class CostCalculationTest {

    @Test
    @DisplayName("TC-19: 10 timer til 500 kr. og 5 timer til 800 kr. koster 9.000 kr.")
    void costIsHoursTimesHourlyRate() {
        // Arrange: to medarbejdere med hver sin timepris
        List<Employee> employees = new ArrayList<>();
        employees.add(createEmployee(1, 500));
        employees.add(createEmployee(2, 800));

        List<Assignment> assignments = new ArrayList<>();
        assignments.add(new Assignment(1, 1, 10)); // opgave 1, medarbejder 1, 10 timer
        assignments.add(new Assignment(1, 2, 5));  // opgave 1, medarbejder 2, 5 timer

        // Act
        double cost = CostService.calculateCost(assignments, employees);

        // Assert: 10 × 500 + 5 × 800 = 5.000 + 4.000 = 9.000
        assertEquals(9000, cost);
    }

    @Test
    @DisplayName("TC-20: Projekt uden tildelte medarbejdere koster 0 kr.")
    void noAssignmentsCostsNothing() {
        List<Employee> employees = new ArrayList<>();
        employees.add(createEmployee(1, 500));

        double cost = CostService.calculateCost(new ArrayList<>(), employees);

        assertEquals(0, cost);
    }

    private Employee createEmployee(int id, double hourlyRate) {
        Employee employee = new Employee();
        employee.setEmployeeId(id);
        employee.setHourlyRate(hourlyRate);
        return employee;
    }
}
