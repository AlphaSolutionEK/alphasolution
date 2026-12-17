package ek.alphasolution.smartprojectplanner.repository;

import ek.alphasolution.smartprojectplanner.model.Status;
import ek.alphasolution.smartprojectplanner.model.SubTask;
import ek.alphasolution.smartprojectplanner.model.Task;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Henter og gemmer opgaver og delopgaver i databasen-.
 */
@Repository
public class TaskRepository {

    private final JdbcTemplate jdbc;

    public TaskRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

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

    public Optional<Task> findById(int id) {
        return jdbc.query("SELECT * FROM task WHERE id = ?", taskMapper, id)
                .stream().findFirst();
    }

    public List<Task> findBySubProjectId(int subProjectId) {
        return jdbc.query("SELECT * FROM task WHERE subproject_id = ? ORDER BY start_date",
                taskMapper, subProjectId);
    }

    /** Alle opgaver i et projekt, på tværs af dets delprojekter. */
    public List<Task> findByProjectId(int projectId) {
        String sql = "SELECT t.* FROM task t JOIN subproject sp ON t.subproject_id = sp.id " +
                "WHERE sp.project_id = ? ORDER BY t.start_date";
        return jdbc.query(sql, taskMapper, projectId);
    }

    public int save(Task task) {
        String sql = "INSERT INTO task (subproject_id, name, description, estimated_hours, start_date, end_date, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, task.getSubProjectId());
            ps.setString(2, task.getName());
            ps.setString(3, task.getDescription());
            ps.setDouble(4, task.getEstimatedHours() == null ? 0 : task.getEstimatedHours());
            ps.setDate(5, Date.valueOf(task.getStartDate()));
            ps.setDate(6, Date.valueOf(task.getEndDate()));
            ps.setString(7, task.getStatus().name());
            return ps;
        }, keyHolder);
        return Objects.requireNonNull(keyHolder.getKey(), "Databasen returnerede intet id").intValue();
    }

    public void update(Task task) {
        jdbc.update("UPDATE task SET name = ?, description = ?, estimated_hours = ?, start_date = ?, end_date = ?, status = ? " +
                        "WHERE id = ?",
                task.getName(), task.getDescription(),
                task.getEstimatedHours() == null ? 0 : task.getEstimatedHours(),
                Date.valueOf(task.getStartDate()), Date.valueOf(task.getEndDate()),
                task.getStatus().name(), task.getTaskId());
    }

    public void updateStatus(int taskId, Status status) {
        jdbc.update("UPDATE task SET status = ? WHERE id = ?", status.name(), taskId);
    }

    public void deleteById(int id) {
        jdbc.update("DELETE FROM task WHERE id = ?", id);
    }

    // ---------- Delopgaver ----------

    public List<SubTask> findSubTasksByTaskId(int taskId) {
        return jdbc.query("SELECT * FROM subtask WHERE task_id = ? ORDER BY id", subTaskMapper, taskId);
    }

    public int saveSubTask(SubTask subTask) {
        String sql = "INSERT INTO subtask (task_id, name, estimated_hours, status) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, subTask.getTaskId());
            ps.setString(2, subTask.getName());
            ps.setDouble(3, subTask.getEstimatedHours());
            ps.setString(4, subTask.getStatus().name());
            return ps;
        }, keyHolder);
        return Objects.requireNonNull(keyHolder.getKey(), "Databasen returnerede intet id").intValue();
    }

    public void updateSubTaskStatus(int subTaskId, Status status) {
        jdbc.update("UPDATE subtask SET status = ? WHERE id = ?", status.name(), subTaskId);
    }

    /** Ændrer navn og estimerede timer på en delopgave (US 6). */
    public void updateSubTask(int subTaskId, String name, double estimatedHours) {
        jdbc.update("UPDATE subtask SET name = ?, estimated_hours = ? WHERE id = ?", name, estimatedHours, subTaskId);
    }

    public void deleteSubTaskById(int id) {
        jdbc.update("DELETE FROM subtask WHERE id = ?", id);
    }//
}
