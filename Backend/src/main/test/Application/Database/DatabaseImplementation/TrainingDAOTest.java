package Application.Database.DatabaseImplementation;

import Application.Database.DatabaseConnection;
import Application.Entities.Base.Employee;
import Application.Entities.Base.Role;
import Application.Entities.Base.Training;
import Application.Entities.DTO.EmployeeAuthenticationDTO;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TrainingDAOTest
{
    private Connection connection;
    private TrainingDAO trainingDAO;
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
    private void deleteTestTraining(String trainingName) throws SQLException
    {
        String sql = "DELETE FROM training WHERE name = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, trainingName);
            statement.executeUpdate();
        }
    }
    private int getTrainingId(String trainingName) throws SQLException
    {
        String sql = "SELECT training_id FROM training WHERE name = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, trainingName);

            try (ResultSet result = statement.executeQuery())
            {
                assertTrue(result.next());

                return result.getInt("training_id");
            }
        }
    }

    @BeforeEach
    void setUp() throws SQLException
    {
        connection = DatabaseConnection.getConnection();

        assertEquals("project_management_test_database",
            connection.getCatalog());

        trainingDAO = new TrainingDAO();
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
    void testAddTrainingToEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String trainingName = "Test Training-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);

            Training training = new Training(0, trainingName);

            trainingDAO.addTrainingToEmployee(employeeId, training);

            String sql =
                "SELECT t.training_id, t.name " +
                    "FROM training t " +
                    "JOIN employee_training et ON t.training_id = et.training_id " +
                    "WHERE et.employee_id = ? AND t.name = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setInt(1, employeeId);
                statement.setString(2, trainingName);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());

                    assertTrue(result.getInt("training_id") > 0);
                    assertEquals(trainingName, result.getString("name"));
                }
            }
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestTraining(trainingName);
        }
    }
    @Test
    void testAddTrainingToNonExistentEmployee() throws Exception
    {
        String trainingName = "Test Training-" + UUID.randomUUID();

        Training training = new Training(0, trainingName);

        try
        {
            RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> trainingDAO.addTrainingToEmployee(-1, training)
            );

            assertInstanceOf(SQLException.class, exception.getCause());

            SQLException sqlException =
                (SQLException) exception.getCause();

            assertEquals("23503", sqlException.getSQLState());

            String sql = "SELECT * FROM training WHERE name = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, trainingName);

                try (ResultSet result = statement.executeQuery())
                {
                    assertFalse(result.next());
                }
            }
        }
        finally
        {
            deleteTestTraining(trainingName);
        }
    }
    @Test
    void testAddNullTraining()
    {
        assertThrows(IllegalArgumentException.class,
            () -> trainingDAO.addTrainingToEmployee(1, null));
    }
    @Test
    void testAddExistingTrainingToEmployee() throws Exception
    {
        String email1 = "test-" + UUID.randomUUID() + "@example.com";
        String email2 = "test-" + UUID.randomUUID() + "@example.com";
        String trainingName = "Test Training-" + UUID.randomUUID();

        try
        {
            int employeeId1 = createTestEmployee(email1);
            int employeeId2 = createTestEmployee(email2);

            Training training1 = new Training(0, trainingName);
            Training training2 = new Training(0, trainingName);

            trainingDAO.addTrainingToEmployee(employeeId1, training1);
            trainingDAO.addTrainingToEmployee(employeeId2, training2);

            String sql = "SELECT COUNT(*) FROM training WHERE name = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, trainingName);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());
                    assertEquals(1, result.getInt(1));
                }
            }

            int trainingId = getTrainingId(trainingName);

            String assignmentSql =
                "SELECT COUNT(*) FROM employee_training " +
                    "WHERE training_id = ? AND employee_id IN (?, ?)";

            try (PreparedStatement statement =
                connection.prepareStatement(assignmentSql))
            {
                statement.setInt(1, trainingId);
                statement.setInt(2, employeeId1);
                statement.setInt(3, employeeId2);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());
                    assertEquals(2, result.getInt(1));
                }
            }
        }
        finally
        {
            deleteTestEmployee(email1);
            deleteTestEmployee(email2);
            deleteTestTraining(trainingName);
        }
    }
    @Test
    void testAddDuplicateTrainingToEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String trainingName = "Test Training-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);

            Training training = new Training(0, trainingName);

            trainingDAO.addTrainingToEmployee(employeeId, training);

            RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> trainingDAO.addTrainingToEmployee(employeeId, training)
            );

            assertInstanceOf(SQLException.class, exception.getCause());

            SQLException sqlException =
                (SQLException) exception.getCause();

            assertEquals("23505", sqlException.getSQLState());

            String sql =
                "SELECT COUNT(*) FROM employee_training WHERE employee_id = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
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
            deleteTestTraining(trainingName);
        }
    }
    @Test
    void testGetTrainingForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String trainingName = "Test Training-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);

            Training training = new Training(0, trainingName);

            trainingDAO.addTrainingToEmployee(employeeId, training);

            int trainingId = getTrainingId(trainingName);

            Training result = trainingDAO.getTrainingForEmployee(
                employeeId, trainingId);

            assertNotNull(result);
            assertEquals(trainingId, result.getId());
            assertEquals(trainingName, result.getName());
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestTraining(trainingName);
        }
    }
    @Test
    void testGetNonExistentTrainingForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        try
        {
            int employeeId = createTestEmployee(email);

            assertThrows(IllegalArgumentException.class,
                () -> trainingDAO.getTrainingForEmployee(employeeId, -1));
        }
        finally
        {
            deleteTestEmployee(email);
        }
    }
    @Test
    void testGetAllTrainingForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        String trainingName1 = "Test Agile-" + UUID.randomUUID();
        String trainingName2 = "Test Cybersecurity-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);

            Training training1 = new Training(0, trainingName1);
            Training training2 = new Training(0, trainingName2);

            trainingDAO.addTrainingToEmployee(employeeId, training1);
            trainingDAO.addTrainingToEmployee(employeeId, training2);

            List<Training> trainingList =
                trainingDAO.getAllTrainingForEmployee(employeeId);

            assertEquals(2, trainingList.size());

            assertTrue(trainingList.stream().anyMatch(training ->
                training.getName().equals(trainingName1)));

            assertTrue(trainingList.stream().anyMatch(training ->
                training.getName().equals(trainingName2)));
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestTraining(trainingName1);
            deleteTestTraining(trainingName2);
        }
    }
    @Test
    void testGetAllTrainingForEmployeeWithNoTraining() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        try
        {
            int employeeId = createTestEmployee(email);

            List<Training> trainingList =
                trainingDAO.getAllTrainingForEmployee(employeeId);

            assertNotNull(trainingList);
            assertTrue(trainingList.isEmpty());
        }
        finally
        {
            deleteTestEmployee(email);
        }
    }
    @Test
    void testTrainingIsSeparatedByEmployee() throws Exception
    {
        String email1 = "test-" + UUID.randomUUID() + "@example.com";
        String email2 = "test-" + UUID.randomUUID() + "@example.com";

        String trainingName = "Test Training-" + UUID.randomUUID();

        try
        {
            int employeeId1 = createTestEmployee(email1);
            int employeeId2 = createTestEmployee(email2);

            Training training = new Training(0, trainingName);

            trainingDAO.addTrainingToEmployee(employeeId1, training);

            int trainingId = getTrainingId(trainingName);

            assertEquals(1,
                trainingDAO.getAllTrainingForEmployee(employeeId1).size());

            assertTrue(
                trainingDAO.getAllTrainingForEmployee(employeeId2).isEmpty());

            assertThrows(IllegalArgumentException.class,
                () -> trainingDAO.getTrainingForEmployee(
                    employeeId2, trainingId));
        }
        finally
        {
            deleteTestEmployee(email1);
            deleteTestEmployee(email2);
            deleteTestTraining(trainingName);
        }
    }
    @Test
    void testDeleteTrainingForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String trainingName = "Test Training-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);

            Training training = new Training(0, trainingName);

            trainingDAO.addTrainingToEmployee(employeeId, training);

            int trainingId = getTrainingId(trainingName);

            assertNotNull(
                trainingDAO.getTrainingForEmployee(employeeId, trainingId));

            trainingDAO.deleteTrainingForEmployee(employeeId, trainingId);

            assertThrows(IllegalArgumentException.class,
                () -> trainingDAO.getTrainingForEmployee(
                    employeeId, trainingId));

            assertTrue(
                trainingDAO.getAllTrainingForEmployee(employeeId).isEmpty());

            // Verify that the original training still exists
            assertEquals(trainingId, getTrainingId(trainingName));
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestTraining(trainingName);
        }
    }
    @Test
    void testDeleteNonExistentTrainingForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        try
        {
            int employeeId = createTestEmployee(email);

            assertThrows(IllegalArgumentException.class,
                () -> trainingDAO.deleteTrainingForEmployee(employeeId, -1));
        }
        finally
        {
            deleteTestEmployee(email);
        }
    }
    @Test
    void testDeletingTrainingDoesNotAffectOtherEmployees() throws Exception
    {
        String email1 = "test-" + UUID.randomUUID() + "@example.com";
        String email2 = "test-" + UUID.randomUUID() + "@example.com";

        String trainingName = "Test Training-" + UUID.randomUUID();

        try
        {
            int employeeId1 = createTestEmployee(email1);
            int employeeId2 = createTestEmployee(email2);

            trainingDAO.addTrainingToEmployee(employeeId1,
                new Training(0, trainingName));

            trainingDAO.addTrainingToEmployee(employeeId2,
                new Training(0, trainingName));

            int trainingId = getTrainingId(trainingName);

            trainingDAO.deleteTrainingForEmployee(employeeId1, trainingId);

            assertTrue(
                trainingDAO.getAllTrainingForEmployee(employeeId1).isEmpty());

            Training remainingTraining =
                trainingDAO.getTrainingForEmployee(employeeId2, trainingId);

            assertNotNull(remainingTraining);
            assertEquals(trainingId, remainingTraining.getId());
            assertEquals(trainingName, remainingTraining.getName());
        }
        finally
        {
            deleteTestEmployee(email1);
            deleteTestEmployee(email2);
            deleteTestTraining(trainingName);
        }
    }
    @Test
    void testDeleteAllTrainingForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        String trainingName1 = "Test Agile-" + UUID.randomUUID();
        String trainingName2 = "Test Cybersecurity-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);

            trainingDAO.addTrainingToEmployee(employeeId,
                new Training(0, trainingName1));

            trainingDAO.addTrainingToEmployee(employeeId,
                new Training(0, trainingName2));

            assertEquals(2,
                trainingDAO.getAllTrainingForEmployee(employeeId).size());

            trainingDAO.deleteAllTrainingForEmployee(employeeId);

            assertTrue(
                trainingDAO.getAllTrainingForEmployee(employeeId).isEmpty());

            // Verify that the employee still exists
            assertNotNull(employeeDAO.getEmployee(employeeId));

            // Verify that the original training records still exist
            assertTrue(getTrainingId(trainingName1) > 0);
            assertTrue(getTrainingId(trainingName2) > 0);
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestTraining(trainingName1);
            deleteTestTraining(trainingName2);
        }
    }
    @Test
    void testDeleteAllTrainingForEmployeeWithNoTraining() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        try
        {
            int employeeId = createTestEmployee(email);

            assertDoesNotThrow(
                () -> trainingDAO.deleteAllTrainingForEmployee(employeeId));

            assertTrue(
                trainingDAO.getAllTrainingForEmployee(employeeId).isEmpty());
        }
        finally
        {
            deleteTestEmployee(email);
        }
    }
    @Test
    void testDeleteAllTrainingForNonExistentEmployee()
    {
        assertThrows(IllegalArgumentException.class,
            () -> trainingDAO.deleteAllTrainingForEmployee(-1));
    }
    @Test
    void testDeleteAllTrainingDoesNotAffectOtherEmployees() throws Exception
    {
        String email1 = "test-" + UUID.randomUUID() + "@example.com";
        String email2 = "test-" + UUID.randomUUID() + "@example.com";

        String trainingName = "Test Training-" + UUID.randomUUID();

        try
        {
            int employeeId1 = createTestEmployee(email1);
            int employeeId2 = createTestEmployee(email2);

            trainingDAO.addTrainingToEmployee(employeeId1,
                new Training(0, trainingName));

            trainingDAO.addTrainingToEmployee(employeeId2,
                new Training(0, trainingName));

            trainingDAO.deleteAllTrainingForEmployee(employeeId1);

            assertTrue(
                trainingDAO.getAllTrainingForEmployee(employeeId1).isEmpty());

            assertEquals(1,
                trainingDAO.getAllTrainingForEmployee(employeeId2).size());

            int trainingId = getTrainingId(trainingName);

            Training result =
                trainingDAO.getTrainingForEmployee(employeeId2, trainingId);

            assertEquals(trainingName, result.getName());
        }
        finally
        {
            deleteTestEmployee(email1);
            deleteTestEmployee(email2);
            deleteTestTraining(trainingName);
        }
    }
}
