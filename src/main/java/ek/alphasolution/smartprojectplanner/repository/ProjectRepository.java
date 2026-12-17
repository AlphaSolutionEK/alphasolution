package ek.alphasolution.smartprojectplanner.repository;

import ek.alphasolution.smartprojectplanner.model.Project;
import ek.alphasolution.smartprojectplanner.model.Status;
import ek.alphasolution.smartprojectplanner.model.SubProject;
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
 * Henter og gemmer projekter og delprojekter i databasen-.
 */
@Repository
public class ProjectRepository {

    private final JdbcTemplate jdbc;

    public ProjectRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Laver én række fra project-tabellen om til et Project-objekt.
    private final RowMapper<Project> projectMapper = (rs, rowNum) -> new Project(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getDate("start_date").toLocalDate(),
            rs.getDate("end_date").toLocalDate(),
            Status.valueOf(rs.getString("status")),
            null);

    private final RowMapper<SubProject> subProjectMapper = (rs, rowNum) -> new SubProject(
            rs.getInt("id"),
            rs.getInt("project_id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getDate("start_date").toLocalDate(),
            rs.getDate("end_date").toLocalDate());

    public List<Project> findAll() {
        return jdbc.query("SELECT * FROM project ORDER BY end_date", projectMapper);
    }

    public Optional<Project> findById(int id) {
        return jdbc.query("SELECT * FROM project WHERE id = ?", projectMapper, id)
                .stream().findFirst();
    }

    /** Gemmer et nyt projekt og returnerer det id, databasen gav det. */
    public int save(Project project) {
        String sql = "INSERT INTO project (name, description, start_date, end_date, status) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, project.getName());
            ps.setString(2, project.getDescription());
            ps.setDate(3, Date.valueOf(project.getStartDate()));
            ps.setDate(4, Date.valueOf(project.getEndDate()));
            ps.setString(5, project.getStatus().name());
            return ps;
        }, keyHolder);
        return Objects.requireNonNull(keyHolder.getKey(), "Databasen returnerede intet id").intValue();
    }

    public void update(Project project) {
        jdbc.update("UPDATE project SET name = ?, description = ?, start_date = ?, end_date = ?, status = ? WHERE id = ?",
                project.getName(), project.getDescription(),
                Date.valueOf(project.getStartDate()), Date.valueOf(project.getEndDate()),
                project.getStatus().name(), project.getProjectId());
    }

    /** Sletter projektet. Delprojekter, opgaver og delopgaver slettes med (ON DELETE CASCADE). */
    public void deleteById(int id) {
        jdbc.update("DELETE FROM project WHERE id = ?", id);
    }

    // ---------- Delprojekter ----------

    public List<SubProject> findSubProjectsByProjectId(int projectId) {
        return jdbc.query("SELECT * FROM subproject WHERE project_id = ? ORDER BY start_date",
                subProjectMapper, projectId);
    }

    public Optional<SubProject> findSubProjectById(int id) {
        return jdbc.query("SELECT * FROM subproject WHERE id = ?", subProjectMapper, id)
                .stream().findFirst();
    }

    public int saveSubProject(SubProject subProject) {
        String sql = "INSERT INTO subproject (project_id, name, description, start_date, end_date) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, subProject.getProjectId());
            ps.setString(2, subProject.getName());
            ps.setString(3, subProject.getDescription());
            ps.setDate(4, Date.valueOf(subProject.getStartDate()));
            ps.setDate(5, Date.valueOf(subProject.getEndDate()));
            return ps;
        }, keyHolder);
        return Objects.requireNonNull(keyHolder.getKey(), "Databasen returnerede intet id").intValue();
    }

    public void updateSubProject(SubProject subProject) {
        jdbc.update("UPDATE subproject SET name = ?, description = ?, start_date = ?, end_date = ? WHERE id = ?",
                subProject.getName(), subProject.getDescription(),
                Date.valueOf(subProject.getStartDate()), Date.valueOf(subProject.getEndDate()),
                subProject.getSubProjectId());
    }

    public void deleteSubProjectById(int id) {
        jdbc.update("DELETE FROM subproject WHERE id = ?", id);
    }
    //
}
