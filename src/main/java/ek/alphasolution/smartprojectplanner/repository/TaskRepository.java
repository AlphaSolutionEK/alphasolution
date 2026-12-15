package ek.alphasolution.smartprojectplanner.repository;

import ek.alphasolution.smartprojectplanner.model.Status;
import ek.alphasolution.smartprojectplanner.model.SubTask;
import ek.alphasolution.smartprojectplanner.model.Task;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Henter og gemmer opgaver og delopgaver i databasen.
 */
@Repository
public class TaskRepository {

    private final JdbcTemplate jdbc;

    public TaskRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Laver én række fra task-tabellen om til et Task-objekt.
    // task-tabellen har ingen medarbejder eller kompetence, så de to sidste felter er null.
    private final RowMapper<Task> taskMapper = (rs, rowNum) -> new Task(
            rs.getInt("id"),
            rs.getInt("subproject_id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getDouble("estimated_hours"),
            rs.getDate("start_date").toLocalDate(),
            rs.getDate("end_date").toLocalDate(),
            Status.valueOf(rs.getString("status")),
            null,
            null);

    // Laver én række fra subtask-tabellen om til et SubTask-objekt.
    // subtask-tabellen har ingen datoer eller medarbejder, så de felter er null.
    private final RowMapper<SubTask> subTaskMapper = (rs, rowNum) -> new SubTask(
            rs.getInt("id"),
            rs.getInt("task_id"),
            rs.getString("name"),
            rs.getDouble("estimated_hours"),
            null,
            null,
            Status.valueOf(rs.getString("status")),
            null);

    /** Returnerer opgaven, eller null hvis den ikke findes. */
    public Task findById(int id) {
        String sql = "SELECT * FROM task WHERE id = ?";
        List<Task> tasks = jdbc.query(sql, taskMapper, id);
        if (tasks.isEmpty()) {
            return null;
        }
        return tasks.get(0);
    }

    public List<Task> findBySubProjectId(int subProjectId) {
        String sql = "SELECT * FROM task WHERE subproject_id = ? ORDER BY start_date";
        return jdbc.query(sql, taskMapper, subProjectId);
    }

    /** Alle opgaver i et projekt. JOIN finder opgaverne gennem delprojekterne. */
    public List<Task> findByProjectId(int projectId) {
        String sql = "SELECT task.* FROM task " +
                "JOIN subproject ON task.subproject_id = subproject.id " +
                "WHERE subproject.project_id = ? ORDER BY task.start_date";
        return jdbc.query(sql, taskMapper, projectId);
    }

    // Kolonnen estimated_hours må ikke være tom, så null bliver til 0 timer.
    private double hoursOrZero(Task task) {
        if (task.getEstimatedHours() == null) {
            return 0;
        }
        return task.getEstimatedHours();
    }

    public void save(Task task) {
        String sql = "INSERT INTO task (subproject_id, name, description, estimated_hours, start_date, end_date, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        jdbc.update(sql,
                task.getSubProjectId(),
                task.getName(),
                task.getDescription(),
                hoursOrZero(task),
                task.getStartDate(),
                task.getEndDate(),
                task.getStatus().name());
    }

    public void update(Task task) {
        String sql = "UPDATE task SET name = ?, description = ?, estimated_hours = ?, start_date = ?, end_date = ?, status = ? " +
                "WHERE id = ?";
        jdbc.update(sql,
                task.getName(),
                task.getDescription(),
                hoursOrZero(task),
                task.getStartDate(),
                task.getEndDate(),
                task.getStatus().name(),
                task.getTaskId());
    }

    public void updateStatus(int taskId, Status status) {
        String sql = "UPDATE task SET status = ? WHERE id = ?";
        jdbc.update(sql, status.name(), taskId);
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM task WHERE id = ?";
        jdbc.update(sql, id);
    }

    // ---------- Delopgaver ----------

    public List<SubTask> findSubTasksByTaskId(int taskId) {
        String sql = "SELECT * FROM subtask WHERE task_id = ? ORDER BY id";
        return jdbc.query(sql, subTaskMapper, taskId);
    }

    public void saveSubTask(SubTask subTask) {
        String sql = "INSERT INTO subtask (task_id, name, estimated_hours, status) VALUES (?, ?, ?, ?)";
        jdbc.update(sql,
                subTask.getTaskId(),
                subTask.getName(),
                subTask.getEstimatedHours(),
                subTask.getStatus().name());
    }

    public void updateSubTaskStatus(int subTaskId, Status status) {
        String sql = "UPDATE subtask SET status = ? WHERE id = ?";
        jdbc.update(sql, status.name(), subTaskId);
    }

    public void deleteSubTaskById(int id) {
        String sql = "DELETE FROM subtask WHERE id = ?";
        jdbc.update(sql, id);
    }//
}
