package Application.Database.DatabaseImplementation;

import Application.Database.DatabaseConnection;
import Application.Entities.Base.Employee;
import Application.Entities.Base.Role;
import Application.Entities.Base.Skill;
import Application.Entities.Base.SkillLevel;
import Application.Entities.DTO.EmployeeAuthenticationDTO;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class SkillDAOTest
{
    private Connection connection;
    private SkillDAO skillDAO;
    private EmployeeDAO employeeDAO;

    private int createTestEmployee(String email) throws Exception
    {
        Employee employee = new Employee(
            0,
            email,
            "Test Employee",
            "Software Engineer",
            35000f,
            Role.EMPLOYEE
        );

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String passwordHash = encoder.encode("TestPassword123");

        EmployeeAuthenticationDTO employeeDTO =
            new EmployeeAuthenticationDTO(employee, email, passwordHash);

        employeeDAO.addEmployee(employeeDTO);

        return employeeDAO.getEmployeeByEmail(email)
            .getEmployee().getId();
    }
    private void deleteTestEmployee(String email) throws SQLException
    {
        String sql = "DELETE FROM employee WHERE email = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, email);
            statement.executeUpdate();
        }
    }
    private void deleteTestSkill(String skillName) throws SQLException
    {
        String sql = "DELETE FROM skill WHERE name = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, skillName);
            statement.executeUpdate();
        }
    }
    private int getSkillId(String skillName) throws SQLException
    {
        String sql = "SELECT skill_id FROM skill WHERE name = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, skillName);

            try (ResultSet result = statement.executeQuery())
            {
                assertTrue(result.next());

                return result.getInt("skill_id");
            }
        }
    }

    @BeforeEach
    void setUp() throws SQLException
    {
        connection = DatabaseConnection.getConnection();

        assertEquals("project_management_test_database",
            connection.getCatalog());

        skillDAO = new SkillDAO();
        employeeDAO = new EmployeeDAO();
    }

    @AfterEach
    void tearDown() throws SQLException
    {
        if (connection != null)
        {
            connection.close();
        }
    }
    @Test
    void testAddSkillToEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String skillName = "Test Skill-" + UUID.randomUUID();

        Employee employee = new Employee(
            0,
            email,
            "Test Employee",
            "Software Engineer",
            35000f,
            Role.EMPLOYEE
        );

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String passwordHash = encoder.encode("TestPassword123");

        EmployeeAuthenticationDTO employeeDTO =
            new EmployeeAuthenticationDTO(employee, email, passwordHash);

        Skill skill = new Skill(0, skillName, SkillLevel.HIGH);

        try
        {
            employeeDAO.addEmployee(employeeDTO);

            int employeeId = employeeDAO.getEmployeeByEmail(email)
                .getEmployee().getId();

            skillDAO.addSkillToEmployee(employeeId, skill);

            String sql =
                "SELECT s.skill_id, s.name, es.level " +
                    "FROM skill s " +
                    "JOIN employee_skill es ON s.skill_id = es.skill_id " +
                    "WHERE es.employee_id = ? AND s.name = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setInt(1, employeeId);
                statement.setString(2, skillName);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());

                    assertTrue(result.getInt("skill_id") > 0);
                    assertEquals(skillName, result.getString("name"));
                    assertEquals("high", result.getString("level"));
                }
            }
        }
        finally
        {
            String deleteEmployeeSql =
                "DELETE FROM employee WHERE email = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(deleteEmployeeSql))
            {
                statement.setString(1, email);
                statement.executeUpdate();
            }

            String deleteSkillSql =
                "DELETE FROM skill WHERE name = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(deleteSkillSql))
            {
                statement.setString(1, skillName);
                statement.executeUpdate();
            }
        }
    }
    @Test
    void testAddSkillToNonExistentEmployee() throws Exception
    {
        String skillName = "Test Skill-" + UUID.randomUUID();

        Skill skill = new Skill(0, skillName, SkillLevel.LOW);

        try
        {
            assertThrows(RuntimeException.class,
                () -> skillDAO.addSkillToEmployee(-1, skill));

            String sql = "SELECT * FROM skill WHERE name = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, skillName);

                try (ResultSet result = statement.executeQuery())
                {
                    assertFalse(result.next());
                }
            }
        }
        finally
        {
            String sql = "DELETE FROM skill WHERE name = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, skillName);
                statement.executeUpdate();
            }
        }
    }
    @Test
    void testAddNullSkill()
    {
        assertThrows(IllegalArgumentException.class,
            () -> skillDAO.addSkillToEmployee(1, null));
    }
    @Test
    void testAddExistingSkillToEmployee() throws Exception
    {
        String email1 = "test-" + UUID.randomUUID() + "@example.com";
        String email2 = "test-" + UUID.randomUUID() + "@example.com";
        String skillName = "Test Skill-" + UUID.randomUUID();

        try
        {
            int employeeId1 = createTestEmployee(email1);
            int employeeId2 = createTestEmployee(email2);

            Skill skill1 = new Skill(0, skillName, SkillLevel.HIGH);
            Skill skill2 = new Skill(0, skillName, SkillLevel.LOW);

            skillDAO.addSkillToEmployee(employeeId1, skill1);
            skillDAO.addSkillToEmployee(employeeId2, skill2);

            String sql = "SELECT COUNT(*) FROM skill WHERE name = ?";

            try (PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, skillName);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());
                    assertEquals(1, result.getInt(1));
                }
            }

            String assignmentSql =
                "SELECT es.employee_id, es.level " +
                    "FROM employee_skill es " +
                    "JOIN skill s ON es.skill_id = s.skill_id " +
                    "WHERE s.name = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(assignmentSql))
            {
                statement.setString(1, skillName);

                try (ResultSet result = statement.executeQuery())
                {
                    int count = 0;

                    while (result.next())
                    {
                        if (result.getInt("employee_id") == employeeId1)
                        {
                            assertEquals("high", result.getString("level"));
                        }
                        else
                        {
                            assertEquals(employeeId2,
                                result.getInt("employee_id"));

                            assertEquals("low", result.getString("level"));
                        }

                        count++;
                    }

                    assertEquals(2, count);
                }
            }
        }
        finally
        {
            deleteTestEmployee(email1);
            deleteTestEmployee(email2);
            deleteTestSkill(skillName);
        }
    }
    @Test
    void testAddDuplicateSkillToEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String skillName = "Test Skill-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);

            Skill skill = new Skill(0, skillName, SkillLevel.HIGH);

            skillDAO.addSkillToEmployee(employeeId, skill);

            RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> skillDAO.addSkillToEmployee(employeeId, skill)
            );

            assertInstanceOf(SQLException.class, exception.getCause());

            SQLException sqlException =
                (SQLException) exception.getCause();

            assertEquals("23505", sqlException.getSQLState());

            String sql =
                "SELECT COUNT(*) FROM employee_skill WHERE employee_id = ?";

            try (PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setInt(1, employeeId);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());
                    assertEquals(1, result.getInt(1));
                }
            }
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestSkill(skillName);
        }
    }
    @Test
    void testGetSkillForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String skillName = "Test Skill-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);

            Skill skill = new Skill(0, skillName, SkillLevel.HIGH);

            skillDAO.addSkillToEmployee(employeeId, skill);

            int skillId = getSkillId(skillName);

            Skill result = skillDAO.getSkillForEmployee(employeeId, skillId);

            assertNotNull(result);
            assertEquals(skillId, result.getId());
            assertEquals(skillName, result.getName());
            assertEquals(SkillLevel.HIGH, result.getLevel());
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestSkill(skillName);
        }
    }
    @Test
    void testGetNonExistentSkillForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        try
        {
            int employeeId = createTestEmployee(email);

            assertThrows(IllegalArgumentException.class,
                () -> skillDAO.getSkillForEmployee(employeeId, -1));
        }
        finally
        {
            deleteTestEmployee(email);
        }
    }
    @Test
    void testGetAllSkillsForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        String skillName1 = "Test Java-" + UUID.randomUUID();
        String skillName2 = "Test Python-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);

            Skill skill1 = new Skill(0, skillName1, SkillLevel.HIGH);
            Skill skill2 = new Skill(0, skillName2, SkillLevel.MEDIUM);

            skillDAO.addSkillToEmployee(employeeId, skill1);
            skillDAO.addSkillToEmployee(employeeId, skill2);

            List<Skill> skills = skillDAO.getAllSkillsForEmployee(employeeId);

            assertEquals(2, skills.size());

            assertTrue(skills.stream().anyMatch(skill ->
                skill.getName().equals(skillName1) &&
                    skill.getLevel() == SkillLevel.HIGH));

            assertTrue(skills.stream().anyMatch(skill ->
                skill.getName().equals(skillName2) &&
                    skill.getLevel() == SkillLevel.MEDIUM));
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestSkill(skillName1);
            deleteTestSkill(skillName2);
        }
    }
    @Test
    void testGetAllSkillsForEmployeeWithNoSkills() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        try
        {
            int employeeId = createTestEmployee(email);

            List<Skill> skills = skillDAO.getAllSkillsForEmployee(employeeId);

            assertNotNull(skills);
            assertTrue(skills.isEmpty());
        }
        finally
        {
            deleteTestEmployee(email);
        }
    }
    @Test
    void testSkillsAreSeparatedByEmployee() throws Exception
    {
        String email1 = "test-" + UUID.randomUUID() + "@example.com";
        String email2 = "test-" + UUID.randomUUID() + "@example.com";

        String skillName = "Test Skill-" + UUID.randomUUID();

        try
        {
            int employeeId1 = createTestEmployee(email1);
            int employeeId2 = createTestEmployee(email2);

            Skill skill = new Skill(0, skillName, SkillLevel.HIGH);

            skillDAO.addSkillToEmployee(employeeId1, skill);

            int skillId = getSkillId(skillName);

            assertEquals(1,
                skillDAO.getAllSkillsForEmployee(employeeId1).size());

            assertTrue(
                skillDAO.getAllSkillsForEmployee(employeeId2).isEmpty());

            assertThrows(IllegalArgumentException.class,
                () -> skillDAO.getSkillForEmployee(employeeId2, skillId));
        }
        finally
        {
            deleteTestEmployee(email1);
            deleteTestEmployee(email2);
            deleteTestSkill(skillName);
        }
    }
    @Test
    void testEditSkillForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String skillName = "Test Skill-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);

            Skill skill = new Skill(0, skillName, SkillLevel.LOW);

            skillDAO.addSkillToEmployee(employeeId, skill);

            int skillId = getSkillId(skillName);

            Skill edited = new Skill(skillId, skillName, SkillLevel.HIGH);

            Skill result = skillDAO.editSkillForEmployee(
                employeeId, skillId, edited);

            assertNotNull(result);
            assertEquals(skillId, result.getId());
            assertEquals(skillName, result.getName());
            assertEquals(SkillLevel.HIGH, result.getLevel());

            // Verify that the changes are saved in the database
            Skill savedSkill = skillDAO.getSkillForEmployee(
                employeeId, skillId);

            assertEquals(edited, savedSkill);
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestSkill(skillName);
        }
    }
    @Test
    void testEditNonExistentSkillForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        try
        {
            int employeeId = createTestEmployee(email);

            Skill skill = new Skill(-1, "Nonexistent Skill", SkillLevel.HIGH);

            assertThrows(IllegalArgumentException.class,
                () -> skillDAO.editSkillForEmployee(employeeId, -1, skill));
        }
        finally
        {
            deleteTestEmployee(email);
        }
    }
    @Test
    void testEditSkillNameThrowsException() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String skillName = "Test Skill-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);

            Skill skill = new Skill(0, skillName, SkillLevel.LOW);

            skillDAO.addSkillToEmployee(employeeId, skill);

            int skillId = getSkillId(skillName);

            Skill edited = new Skill(
                skillId, "Different Skill", SkillLevel.HIGH);

            assertThrows(IllegalArgumentException.class,
                () -> skillDAO.editSkillForEmployee(
                    employeeId, skillId, edited));

            Skill result = skillDAO.getSkillForEmployee(employeeId, skillId);

            assertEquals(skillName, result.getName());
            assertEquals(SkillLevel.LOW, result.getLevel());
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestSkill(skillName);
        }
    }
    @Test
    void testEditingSkillDoesNotAffectOtherEmployees() throws Exception
    {
        String email1 = "test-" + UUID.randomUUID() + "@example.com";
        String email2 = "test-" + UUID.randomUUID() + "@example.com";
        String skillName = "Test Skill-" + UUID.randomUUID();

        try
        {
            int employeeId1 = createTestEmployee(email1);
            int employeeId2 = createTestEmployee(email2);

            skillDAO.addSkillToEmployee(employeeId1,
                new Skill(0, skillName, SkillLevel.LOW));

            skillDAO.addSkillToEmployee(employeeId2,
                new Skill(0, skillName, SkillLevel.MEDIUM));

            int skillId = getSkillId(skillName);

            Skill edited = new Skill(skillId, skillName, SkillLevel.HIGH);

            skillDAO.editSkillForEmployee(employeeId1, skillId, edited);

            assertEquals(SkillLevel.HIGH,
                skillDAO.getSkillForEmployee(employeeId1, skillId).getLevel());

            assertEquals(SkillLevel.MEDIUM,
                skillDAO.getSkillForEmployee(employeeId2, skillId).getLevel());
        }
        finally
        {
            deleteTestEmployee(email1);
            deleteTestEmployee(email2);
            deleteTestSkill(skillName);
        }
    }
    @Test
    void testDeleteSkillForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String skillName = "Test Skill-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);

            Skill skill = new Skill(0, skillName, SkillLevel.HIGH);

            skillDAO.addSkillToEmployee(employeeId, skill);

            int skillId = getSkillId(skillName);

            assertNotNull(
                skillDAO.getSkillForEmployee(employeeId, skillId));

            skillDAO.deleteSkillForEmployee(employeeId, skillId);

            assertThrows(IllegalArgumentException.class,
                () -> skillDAO.getSkillForEmployee(employeeId, skillId));

            assertTrue(
                skillDAO.getAllSkillsForEmployee(employeeId).isEmpty());

            // Verify that the original skill still exists
            assertEquals(skillId, getSkillId(skillName));
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestSkill(skillName);
        }
    }
    @Test
    void testDeleteNonExistentSkillForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        try
        {
            int employeeId = createTestEmployee(email);

            assertThrows(IllegalArgumentException.class,
                () -> skillDAO.deleteSkillForEmployee(employeeId, -1));
        }
        finally
        {
            deleteTestEmployee(email);
        }
    }
    @Test
    void testDeletingSkillDoesNotAffectOtherEmployees() throws Exception
    {
        String email1 = "test-" + UUID.randomUUID() + "@example.com";
        String email2 = "test-" + UUID.randomUUID() + "@example.com";
        String skillName = "Test Skill-" + UUID.randomUUID();

        try
        {
            int employeeId1 = createTestEmployee(email1);
            int employeeId2 = createTestEmployee(email2);

            skillDAO.addSkillToEmployee(employeeId1,
                new Skill(0, skillName, SkillLevel.HIGH));

            skillDAO.addSkillToEmployee(employeeId2,
                new Skill(0, skillName, SkillLevel.LOW));

            int skillId = getSkillId(skillName);

            skillDAO.deleteSkillForEmployee(employeeId1, skillId);

            assertTrue(
                skillDAO.getAllSkillsForEmployee(employeeId1).isEmpty());

            Skill remainingSkill =
                skillDAO.getSkillForEmployee(employeeId2, skillId);

            assertNotNull(remainingSkill);
            assertEquals(skillName, remainingSkill.getName());
            assertEquals(SkillLevel.LOW, remainingSkill.getLevel());
        }
        finally
        {
            deleteTestEmployee(email1);
            deleteTestEmployee(email2);
            deleteTestSkill(skillName);
        }
    }
    @Test
    void testDeleteAllSkillsForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        String skillName1 = "Test Java-" + UUID.randomUUID();
        String skillName2 = "Test Python-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);

            skillDAO.addSkillToEmployee(employeeId,
                new Skill(0, skillName1, SkillLevel.HIGH));

            skillDAO.addSkillToEmployee(employeeId,
                new Skill(0, skillName2, SkillLevel.MEDIUM));

            assertEquals(2,
                skillDAO.getAllSkillsForEmployee(employeeId).size());

            skillDAO.deleteAllSkillsForEmployee(employeeId);

            assertTrue(
                skillDAO.getAllSkillsForEmployee(employeeId).isEmpty());

            // Verify that the employee still exists
            assertNotNull(employeeDAO.getEmployee(employeeId));

            // Verify that the skills still exist
            assertTrue(getSkillId(skillName1) > 0);
            assertTrue(getSkillId(skillName2) > 0);
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestSkill(skillName1);
            deleteTestSkill(skillName2);
        }
    }
    @Test
    void testDeleteAllSkillsForEmployeeWithNoSkills() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        try
        {
            int employeeId = createTestEmployee(email);

            assertDoesNotThrow(
                () -> skillDAO.deleteAllSkillsForEmployee(employeeId));

            assertTrue(
                skillDAO.getAllSkillsForEmployee(employeeId).isEmpty());
        }
        finally
        {
            deleteTestEmployee(email);
        }
    }
    @Test
    void testDeleteAllSkillsForNonExistentEmployee()
    {
        assertThrows(IllegalArgumentException.class,
            () -> skillDAO.deleteAllSkillsForEmployee(-1));
    }
    @Test
    void testDeleteAllSkillsDoesNotAffectOtherEmployees() throws Exception
    {
        String email1 = "test-" + UUID.randomUUID() + "@example.com";
        String email2 = "test-" + UUID.randomUUID() + "@example.com";
        String skillName = "Test Skill-" + UUID.randomUUID();

        try
        {
            int employeeId1 = createTestEmployee(email1);
            int employeeId2 = createTestEmployee(email2);

            skillDAO.addSkillToEmployee(employeeId1,
                new Skill(0, skillName, SkillLevel.HIGH));

            skillDAO.addSkillToEmployee(employeeId2,
                new Skill(0, skillName, SkillLevel.MEDIUM));

            skillDAO.deleteAllSkillsForEmployee(employeeId1);

            assertTrue(
                skillDAO.getAllSkillsForEmployee(employeeId1).isEmpty());

            assertEquals(1,
                skillDAO.getAllSkillsForEmployee(employeeId2).size());

            int skillId = getSkillId(skillName);

            assertEquals(SkillLevel.MEDIUM,
                skillDAO.getSkillForEmployee(employeeId2, skillId).getLevel());
        }
        finally
        {
            deleteTestEmployee(email1);
            deleteTestEmployee(email2);
            deleteTestSkill(skillName);
        }
    }
}
