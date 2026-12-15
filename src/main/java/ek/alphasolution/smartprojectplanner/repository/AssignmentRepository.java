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

    // Laver én række fra assignment-tabellen om til et Assignment-objekt.
    private final RowMapper<Assignment> assignmentMapper = (rs, rowNum) -> new Assignment(
            rs.getInt("task_id"),
            rs.getInt("employee_id"),
            rs.getDouble("assigned_hours"));

    /** Tildeler en medarbejder til en opgave med et antal timer. */
    public void save(Assignment assignment) {
        String sql = "INSERT INTO assignment (task_id, employee_id, assigned_hours) VALUES (?, ?, ?)";
        jdbc.update(sql, assignment.getTaskId(), assignment.getEmployeeId(), assignment.getAssignedHours());
    }

    /** Ændrer antallet af timer på en tildeling, der allerede findes. */
    public void updateHours(Assignment assignment) {
        String sql = "UPDATE assignment SET assigned_hours = ? WHERE task_id = ? AND employee_id = ?";
        jdbc.update(sql, assignment.getAssignedHours(), assignment.getTaskId(), assignment.getEmployeeId());
    }

    public List<Assignment> findByTaskId(int taskId) {
        String sql = "SELECT * FROM assignment WHERE task_id = ?";
        return jdbc.query(sql, assignmentMapper, taskId);
    }

    public List<Assignment> findByEmployeeId(int employeeId) {
        String sql = "SELECT * FROM assignment WHERE employee_id = ?";
        return jdbc.query(sql, assignmentMapper, employeeId);
    }

    public void delete(int taskId, int employeeId) {
        String sql = "DELETE FROM assignment WHERE task_id = ? AND employee_id = ?";
        jdbc.update(sql, taskId, employeeId);
    }
}
