package Application.Database;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseConnectionTest
{
    @Test
    void testDatabaseConnection() throws SQLException
    {
        try (Connection connection = DatabaseConnection.getConnection())
        {
            assertNotNull(connection);
            assertFalse(connection.isClosed());
            assertTrue(connection.isValid(5));
        }
    }
    @Test
    void testConnectionToTestDatabase() throws SQLException
    {
        try (Connection connection = DatabaseConnection.getConnection())
        {
            assertEquals("project_management_test_database",
                connection.getCatalog());
        }
    }
}