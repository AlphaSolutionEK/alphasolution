package ek.alphasolution.smartprojectplanner.repository;

import ek.alphasolution.smartprojectplanner.model.Project;
import ek.alphasolution.smartprojectplanner.model.Status;
import ek.alphasolution.smartprojectplanner.model.SubProject;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Henter og gemmer projekter og delprojekter i databasen.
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

    // Laver én række fra subproject-tabellen om til et SubProject-objekt.
    private final RowMapper<SubProject> subProjectMapper = (rs, rowNum) -> new SubProject(
            rs.getInt("id"),
            rs.getInt("project_id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getDate("start_date").toLocalDate(),
            rs.getDate("end_date").toLocalDate());

    public List<Project> findAll() {
        String sql = "SELECT * FROM project ORDER BY end_date";
        return jdbc.query(sql, projectMapper);
    }

    /** Returnerer projektet, eller null hvis der ikke findes et projekt med det id. */
    public Project findById(int id) {
        String sql = "SELECT * FROM project WHERE id = ?";
        List<Project> projects = jdbc.query(sql, projectMapper, id);
        if (projects.isEmpty()) {
            return null;
        }
        return projects.get(0);
    }

    public void save(Project project) {
        String sql = "INSERT INTO project (name, description, start_date, end_date, status) VALUES (?, ?, ?, ?, ?)";
        jdbc.update(sql,
                project.getName(),
                project.getDescription(),
                project.getStartDate(),
                project.getEndDate(),
                project.getStatus().name());
    }

    public void update(Project project) {
        String sql = "UPDATE project SET name = ?, description = ?, start_date = ?, end_date = ?, status = ? WHERE id = ?";
        jdbc.update(sql,
                project.getName(),
                project.getDescription(),
                project.getStartDate(),
                project.getEndDate(),
                project.getStatus().name(),
                project.getProjectId());
    }

    /** Sletter projektet. Delprojekter, opgaver og delopgaver slettes med (ON DELETE CASCADE). */
    public void deleteById(int id) {
        String sql = "DELETE FROM project WHERE id = ?";
        jdbc.update(sql, id);
    }

    // ---------- Delprojekter ----------

    public List<SubProject> findSubProjectsByProjectId(int projectId) {
        String sql = "SELECT * FROM subproject WHERE project_id = ? ORDER BY start_date";
        return jdbc.query(sql, subProjectMapper, projectId);
    }

    /** Returnerer delprojektet, eller null hvis det ikke findes. */
    public SubProject findSubProjectById(int id) {
        String sql = "SELECT * FROM subproject WHERE id = ?";
        List<SubProject> subProjects = jdbc.query(sql, subProjectMapper, id);
        if (subProjects.isEmpty()) {
            return null;
        }
        return subProjects.get(0);
    }

    public void saveSubProject(SubProject subProject) {
        String sql = "INSERT INTO subproject (project_id, name, description, start_date, end_date) VALUES (?, ?, ?, ?, ?)";
        jdbc.update(sql,
                subProject.getProjectId(),
                subProject.getName(),
                subProject.getDescription(),
                subProject.getStartDate(),
                subProject.getEndDate());
    }

    public void updateSubProject(SubProject subProject) {
        String sql = "UPDATE subproject SET name = ?, description = ?, start_date = ?, end_date = ? WHERE id = ?";
        jdbc.update(sql,
                subProject.getName(),
                subProject.getDescription(),
                subProject.getStartDate(),
                subProject.getEndDate(),
                subProject.getSubProjectId());
    }

    public void deleteSubProjectById(int id) {
        String sql = "DELETE FROM subproject WHERE id = ?";
        jdbc.update(sql, id);
    }
    //
}
