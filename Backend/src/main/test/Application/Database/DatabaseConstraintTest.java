package Application.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseConstraintTest {
    private static final String URL = "jdbc:postgresql://localhost:5432/project_management_test_database";
    private static final String USER = "postgres";
    private static final String PASSWORD = System.getenv("DB_PASSWORD");
    private Connection connection;
    @BeforeEach
    void setUp() throws SQLException
    {
        connection = DriverManager.getConnection(URL, USER, PASSWORD);
        connection.setAutoCommit(false);
    }
    @AfterEach
    void tearDown() throws SQLException
    {
        if (connection != null)
        {
            try
            {
                connection.rollback();
            }
            finally
            {
                connection.close();
            }
        }
    }
    @Test
    void testNegativeSalaryIsRejected() throws SQLException
    {
        String sql = "INSERT INTO employee (name, email, position, salary, password_hash) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, "Test Employee");
            statement.setString(2, "test@example.com");
            statement.setString(3, "Developer");
            statement.setInt(4, -5000);
            statement.setString(5, "Test123");

            SQLException exception = assertThrows(
                SQLException.class, statement::executeUpdate);
            assertEquals("23514", exception.getSQLState());
        }
    }
    @Test
    void testNullEmployeeNameIsRejected() throws SQLException
    {
        String sql = "INSERT INTO employee (name, email, position, salary, password_hash) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, null);
            statement.setString(2, "test@example.com");
            statement.setString(3, "Developer");
            statement.setInt(4, 40000);
            statement.setString(5, "Test123");

            SQLException exception = assertThrows(SQLException.class, statement::executeUpdate);
            assertEquals("23502", exception.getSQLState());
        }
    }
    @Test
    void testDuplicateSkillNameIsRejected() throws SQLException
    {
        String sql = "INSERT INTO skill (name) VALUES (?)";
        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, "Java");
            statement.executeUpdate();

            SQLException exception = assertThrows(SQLException.class, statement::executeUpdate);
            assertEquals("23505", exception.getSQLState());
        }
    }
    @Test
    void testDuplicateTrainingNameIsRejected() throws SQLException
    {
        String sql = "INSERT INTO training (name) VALUES (?)";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, "Software Testing");
            statement.executeUpdate();

            SQLException exception = assertThrows(SQLException.class, statement::executeUpdate);
            assertEquals("23505", exception.getSQLState());
        }
    }
    @Test
    void testDuplicateEmailIsRejected() throws SQLException
    {
        String sql = "INSERT INTO employee (name, email, position, salary, password_hash) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, "John");
            statement.setString(2, "john@example.com");
            statement.setString(3, "Developer");
            statement.setInt(4, 40000);
            statement.setString(5, "Test123");

            statement.executeUpdate();

            statement.setString(1, "James");

            SQLException exception = assertThrows(SQLException.class, statement::executeUpdate);

            assertEquals("23505", exception.getSQLState());
        }
    }
    @Test
    void testNullEmailIsRejected() throws SQLException
    {
        String sql = "INSERT INTO employee (name, email, position, salary, password_hash) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, "John");
            statement.setString(2, null);
            statement.setString(3, "Developer");
            statement.setInt(4, 40000);
            statement.setString(5, "Test123");

            SQLException exception = assertThrows(SQLException.class, statement::executeUpdate);

            assertEquals("23502", exception.getSQLState());
        }
    }
    @Test
    void testNullPasswordIsRejected() throws SQLException
    {
        String sql = "INSERT INTO employee (name, email, position, salary, password_hash) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, "John");
            statement.setString(2, "john@example.com");
            statement.setString(3, "Developer");
            statement.setInt(4, 40000);
            statement.setString(5, null);

            SQLException exception = assertThrows(SQLException.class, statement::executeUpdate);

            assertEquals("23502", exception.getSQLState());
        }
    }
    @Test
    void testInvalidRoleIsRejected() throws SQLException
    {
        String sql = "INSERT INTO employee (name, email, position, salary, password_hash, role) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, "John");
            statement.setString(2, "john@example.com");
            statement.setString(3, "Developer");
            statement.setInt(4, 40000);
            statement.setString(5, "Test123");
            statement.setString(6, "admin");

            SQLException exception = assertThrows(SQLException.class, statement::executeUpdate);

            assertEquals("23514", exception.getSQLState());
        }
    }
    @Test
    void testDefaultRoleIsEmployee() throws SQLException
    {
        String sql = "INSERT INTO employee (name, email, position, salary, password_hash) VALUES (?, ?, ?, ?, ?) RETURNING role";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, "John");
            statement.setString(2, "john@example.com");
            statement.setString(3, "Developer");
            statement.setInt(4, 40000);
            statement.setString(5, "Test123");

            try (ResultSet result = statement.executeQuery())
            {
                assertTrue(result.next());
                assertEquals("employee", result.getString("role"));
            }
        }
    }
    @Test
    void testManagerRoleIsAccepted() throws SQLException
    {
        String sql = "INSERT INTO employee (name, email, position, salary, password_hash, role) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, "John");
            statement.setString(2, "john@example.com");
            statement.setString(3, "Project Manager");
            statement.setInt(4, 48000);
            statement.setString(5, "Test123");
            statement.setString(6, "manager");

            assertEquals(1, statement.executeUpdate());
        }
    }
}
