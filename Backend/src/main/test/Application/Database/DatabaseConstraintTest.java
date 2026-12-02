package Application.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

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
        String sql = "INSERT INTO employee (name, position, salary) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, "Test Employee");
            statement.setString(2, "Developer");
            statement.setInt(3, -5000);

            SQLException exception = assertThrows(
                SQLException.class,
                statement::executeUpdate
            );
            assertEquals("23514", exception.getSQLState());
        }
    }
    @Test
    void testNullEmployeeNameIsRejected() throws SQLException
    {
        String sql = "INSERT INTO employee (name, position, salary) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, null);
            statement.setString(2, "Developer");
            statement.setInt(3, 40000);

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
}
