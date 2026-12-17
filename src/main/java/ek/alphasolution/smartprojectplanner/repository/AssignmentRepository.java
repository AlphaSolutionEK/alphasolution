package ek.alphasolution.smartprojectplanner.repository;
//
import ek.alphasolution.smartprojectplanner.model.Assignment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
//
/**
 * Henter og gemmer tildelinger af medarbejdere til opgaver (tabellen assignment).
 */
@Repository
public class AssignmentRepository {

    private final JdbcTemplate jdbc;

    public AssignmentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Assignment> assignmentMapper = (rs, rowNum) -> new Assignment(
            rs.getInt("task_id"),
            rs.getInt("employee_id"),
            rs.getDouble("assigned_hours"));

    /** Tildeler en medarbejder til en opgave. Findes tildelingen allerede, opdateres timerne-. */
    public void save(Assignment assignment) {
        jdbc.update("INSERT INTO assignment (task_id, employee_id, assigned_hours) VALUES (?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE assigned_hours = VALUES(assigned_hours)",
                assignment.getTaskId(), assignment.getEmployeeId(), assignment.getAssignedHours());
    }

    public List<Assignment> findByTaskId(int taskId) {
        return jdbc.query("SELECT * FROM assignment WHERE task_id = ?", assignmentMapper, taskId);
    }

    public List<Assignment> findByEmployeeId(int employeeId) {
        return jdbc.query("SELECT * FROM assignment WHERE employee_id = ?", assignmentMapper, employeeId);
    }

    public void delete(int taskId, int employeeId) {
        jdbc.update("DELETE FROM assignment WHERE task_id = ? AND employee_id = ?", taskId, employeeId);
    }
}
