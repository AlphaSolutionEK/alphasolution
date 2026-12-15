package ek.alphasolution.smartprojectplanner.repository;

import ek.alphasolution.smartprojectplanner.model.Employee;
import ek.alphasolution.smartprojectplanner.model.Skill;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
//
/**
 * Henter og gemmer medarbejdere og deres kompetencer i databasen.
 */
@Repository
public class EmployeeRepository {

    private final JdbcTemplate jdbc;

    public EmployeeRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Laver én række fra employee-tabellen om til et Employee-objekt.
    private final RowMapper<Employee> employeeMapper = (rs, rowNum) -> {
        Employee employee = new Employee();
        employee.setEmployeeId(rs.getInt("id"));
        employee.setName(rs.getString("name"));
        employee.setEmail(rs.getString("email"));
        employee.setDailyCapacity(rs.getDouble("daily_capacity"));
        return employee;
    };

    // Laver én række fra skill-tabellen om til et Skill-objekt.
    private final RowMapper<Skill> skillMapper = (rs, rowNum) -> new Skill(
            rs.getInt("id"),
            rs.getString("name"));

    /** Alle medarbejdere, hver med deres kompetencer. */
    public List<Employee> findAll() {
        String sql = "SELECT * FROM employee ORDER BY name";
        List<Employee> employees = jdbc.query(sql, employeeMapper);
        for (Employee employee : employees) {
            employee.setSkills(findSkillsByEmployeeId(employee.getEmployeeId()));
        }
        return employees;
    }

    /** Returnerer medarbejderen med kompetencer, eller null hvis den ikke findes. */
    public Employee findById(int id) {
        String sql = "SELECT * FROM employee WHERE id = ?";
        List<Employee> employees = jdbc.query(sql, employeeMapper, id);
        if (employees.isEmpty()) {
            return null;
        }
        Employee employee = employees.get(0);
        employee.setSkills(findSkillsByEmployeeId(id));
        return employee;
    }

    public void save(Employee employee) {
        String sql = "INSERT INTO employee (name, email, daily_capacity) VALUES (?, ?, ?)";
        jdbc.update(sql, employee.getName(), employee.getEmail(), employee.getDailyCapacity());
    }

    public void update(Employee employee) {
        String sql = "UPDATE employee SET name = ?, email = ?, daily_capacity = ? WHERE id = ?";
        jdbc.update(sql, employee.getName(), employee.getEmail(), employee.getDailyCapacity(), employee.getEmployeeId());
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM employee WHERE id = ?";
        jdbc.update(sql, id);
    }

    // ---------- Kompetencer ----------

    public List<Skill> findAllSkills() {
        String sql = "SELECT * FROM skill ORDER BY name";
        return jdbc.query(sql, skillMapper);
    }

    /** Kompetencerne for én medarbejder. JOIN går gennem koblingstabellen employee_skill. */
    public List<Skill> findSkillsByEmployeeId(int employeeId) {
        String sql = "SELECT skill.* FROM skill " +
                "JOIN employee_skill ON skill.id = employee_skill.skill_id " +
                "WHERE employee_skill.employee_id = ? ORDER BY skill.name";
        return jdbc.query(sql, skillMapper, employeeId);
    }

    public void addSkill(int employeeId, int skillId) {
        String sql = "INSERT INTO employee_skill (employee_id, skill_id) VALUES (?, ?)";
        jdbc.update(sql, employeeId, skillId);
    }

    public void removeSkill(int employeeId, int skillId) {
        String sql = "DELETE FROM employee_skill WHERE employee_id = ? AND skill_id = ?";
        jdbc.update(sql, employeeId, skillId);
    }
}
