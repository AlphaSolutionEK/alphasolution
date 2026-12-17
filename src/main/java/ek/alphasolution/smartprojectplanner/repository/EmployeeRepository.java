package ek.alphasolution.smartprojectplanner.repository;

import ek.alphasolution.smartprojectplanner.model.Employee;
import ek.alphasolution.smartprojectplanner.model.Role;
import ek.alphasolution.smartprojectplanner.model.Skill;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
//
/**
 *gg Henter og gemmer medarbejdere og deres kompetencer i databasen-.
 */
@Repository
public class EmployeeRepository {

    private final JdbcTemplate jdbc;

    public EmployeeRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Employee> employeeMapper = (rs, rowNum) -> {
        Employee employee = new Employee();
        employee.setEmployeeId(rs.getInt("id"));
        employee.setName(rs.getString("name"));
        employee.setEmail(rs.getString("email"));
        employee.setDailyCapacity(rs.getDouble("daily_capacity"));
        employee.setPassword(rs.getString("password"));
        employee.setRole(Role.valueOf(rs.getString("role")));
        employee.setHourlyRate(rs.getDouble("hourly_rate"));
        return employee;
    };

    private final RowMapper<Skill> skillMapper = (rs, rowNum) -> new Skill(
            rs.getInt("id"),
            rs.getString("name"));

    public List<Employee> findAll() {
        List<Employee> employees = jdbc.query("SELECT * FROM employee ORDER BY name", employeeMapper);
        employees.forEach(e -> e.setSkills(findSkillsByEmployeeId(e.getEmployeeId())));
        return employees;
    }

    public Optional<Employee> findById(int id) {
        Optional<Employee> employee = jdbc.query("SELECT * FROM employee WHERE id = ?", employeeMapper, id)
                .stream().findFirst();
        employee.ifPresent(e -> e.setSkills(findSkillsByEmployeeId(id)));
        return employee;
    }

    /** US 19: Finder medarbejderen med den e-mail, der bruges til at logge ind. Null hvis ingen findes. */
    public Employee findByEmail(String email) {
        List<Employee> employees = jdbc.query("SELECT * FROM employee WHERE email = ?", employeeMapper, email);
        if (employees.isEmpty()) {
            return null;
        }
        return employees.get(0);
    }

    public int save(Employee employee) {
        String sql = "INSERT INTO employee (name, email, daily_capacity, password, role, hourly_rate) VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, employee.getName());
            ps.setString(2, employee.getEmail());
            ps.setDouble(3, employee.getDailyCapacity());
            ps.setString(4, employee.getPassword());
            ps.setString(5, employee.getRole().name());
            ps.setDouble(6, employee.getHourlyRate());
            return ps;
        }, keyHolder);
        return Objects.requireNonNull(keyHolder.getKey(), "Databasen returnerede intet id").intValue();
    }

    public void update(Employee employee) {
        jdbc.update("UPDATE employee SET name = ?, email = ?, daily_capacity = ?, password = ?, role = ?, hourly_rate = ? WHERE id = ?",
                employee.getName(), employee.getEmail(), employee.getDailyCapacity(),
                employee.getPassword(), employee.getRole().name(), employee.getHourlyRate(), employee.getEmployeeId());
    }

    public void deleteById(int id) {
        jdbc.update("DELETE FROM employee WHERE id = ?", id);
    }

    // ---------- Kompetencer ----------

    public List<Skill> findAllSkills() {
        return jdbc.query("SELECT * FROM skill ORDER BY name", skillMapper);
    }

    public List<Skill> findSkillsByEmployeeId(int employeeId) {
        String sql = "SELECT s.* FROM skill s JOIN employee_skill es ON s.id = es.skill_id " +
                "WHERE es.employee_id = ? ORDER BY s.name";
        return jdbc.query(sql, skillMapper, employeeId);
    }

    public void addSkill(int employeeId, int skillId) {
        jdbc.update("INSERT IGNORE INTO employee_skill (employee_id, skill_id) VALUES (?, ?)", employeeId, skillId);
    }

    public void removeSkill(int employeeId, int skillId) {
        jdbc.update("DELETE FROM employee_skill WHERE employee_id = ? AND skill_id = ?", employeeId, skillId);
    }
}
