package Application.Database.DatabaseImplementation;

import Application.Database.DatabaseConnection;
import Application.Entities.Base.Project;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProjectDAOTest {
    private ProjectDAO projectDAO;
    private Connection connection;
    @BeforeEach
    void setup() throws SQLException{
        connection = DatabaseConnection.getConnection();
        assertEquals("project_management_test_database", connection.getCatalog());
        projectDAO = new ProjectDAO();
    }
    @AfterEach
    void teardown() throws SQLException{
        if (connection != null){
            connection.close();
        }
    }
    @Test
    void testAddProject() throws Exception{
        Project project = new Project("Test Project", "Test description");
        projectDAO.addProject(project);

        String sql = "SELECT * FROM project WHERE name = ?";

        try(PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, "Test Project");

            ResultSet result = statement.executeQuery();

            assertTrue(result.next());
            assertEquals(project.getProjectName(), result.getString("name"));
            assertEquals(project.getDescription(), result.getString("description"));
        }
        finally {
            String deleteSql = "DELETE FROM project WHERE name = ?";

            try(PreparedStatement statement = connection.prepareStatement(deleteSql)){
                statement.setString(1, "Test Project");
                statement.executeUpdate();
            }
        }
    }
}
