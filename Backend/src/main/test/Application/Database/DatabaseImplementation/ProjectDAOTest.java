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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import Application.Exception.NullSavedToDatabaseException;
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
    void testAddProject() throws Exception
    {
        String projectName = "Test Project-" + java.util.UUID.randomUUID();

        Project project = new Project(
            0,
            projectName,
            "Test description"
        );

        try
        {
            projectDAO.addProject(project);

            String sql = "SELECT * FROM project WHERE name = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, projectName);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());

                    assertTrue(result.getInt("project_id") > 0);

                    assertEquals(project.getProjectName(),
                        result.getString("name"));

                    assertEquals(project.getDescription(),
                        result.getString("description"));
                }
            }
        }
        finally
        {
            String sql = "DELETE FROM project WHERE name = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, projectName);
                statement.executeUpdate();
            }
        }
    }
    @Test
    void testAddNullProject()
    {
        assertThrows(NullSavedToDatabaseException.class,
            () -> projectDAO.addProject(null));
    }
    @Test
    void testGetProject() throws Exception
    {
        String projectName = "Test Project-" + java.util.UUID.randomUUID();

        Project project = new Project(0, projectName, "Test description");

        try
        {
            projectDAO.addProject(project);

            String sql = "SELECT project_id FROM project WHERE name = ?";
            int id;

            try (PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, projectName);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());
                    id = result.getInt("project_id");
                }
            }

            Project result = projectDAO.getProject(id);

            assertNotNull(result);
            assertEquals(id, result.getId());
            assertEquals(project.getProjectName(), result.getProjectName());
            assertEquals(project.getDescription(), result.getDescription());
        }
        finally
        {
            String sql = "DELETE FROM project WHERE name = ?";

            try (PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, projectName);
                statement.executeUpdate();
            }
        }
    }
    @Test
    void testGetNonExistentProject()
    {
        assertThrows(IllegalArgumentException.class,
            () -> projectDAO.getProject(-1));
    }
    @Test
    void testGetAllProjects() throws Exception
    {
        String projectName1 = "Test Project One-" + java.util.UUID.randomUUID();
        String projectName2 = "Test Project Two-" + java.util.UUID.randomUUID();

        Project project1 = new Project(0, projectName1, "First description");
        Project project2 = new Project(0, projectName2, "Second description");

        int initialSize = projectDAO.getAllProjects().size();

        try
        {
            projectDAO.addProject(project1);
            projectDAO.addProject(project2);

            List<Project> projects = projectDAO.getAllProjects();

            assertEquals(initialSize + 2, projects.size());

            assertTrue(projects.stream().anyMatch(project ->
                project.getId() > 0 &&
                    project.getProjectName().equals(projectName1) &&
                    project.getDescription().equals("First description")));

            assertTrue(projects.stream().anyMatch(project ->
                project.getId() > 0 &&
                    project.getProjectName().equals(projectName2) &&
                    project.getDescription().equals("Second description")));
        }
        finally
        {
            String sql = "DELETE FROM project WHERE name IN (?, ?)";

            try (PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, projectName1);
                statement.setString(2, projectName2);
                statement.executeUpdate();
            }
        }
    }
    @Test
    void testEditProject() throws Exception
    {
        String projectName = "Test Project-" + java.util.UUID.randomUUID();
        String updatedName = "Updated Project-" + java.util.UUID.randomUUID();

        Project project = new Project(0, projectName, "Original description");

        try
        {
            projectDAO.addProject(project);

            String sql = "SELECT project_id FROM project WHERE name = ?";
            int id;

            try (PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, projectName);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());
                    id = result.getInt("project_id");
                }
            }

            Project edited = new Project(id, updatedName, "Updated description");

            Project result = projectDAO.editProject(id, edited);

            assertNotNull(result);
            assertEquals(id, result.getId());
            assertEquals(updatedName, result.getProjectName());
            assertEquals("Updated description", result.getDescription());

            // Verify that the changes are saved in the database
            Project savedProject = projectDAO.getProject(id);

            assertEquals(edited, savedProject);
        }
        finally
        {
            String sql = "DELETE FROM project WHERE name IN (?, ?)";

            try (PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, projectName);
                statement.setString(2, updatedName);
                statement.executeUpdate();
            }
        }
    }
    @Test
    void testEditNonExistentProject()
    {
        Project project = new Project(
            -1,
            "Nonexistent Project",
            "Test description"
        );

        assertThrows(IllegalArgumentException.class,
            () -> projectDAO.editProject(-1, project));
    }
    @Test
    void testDeleteProject() throws Exception
    {
        String projectName = "Test Project-" + java.util.UUID.randomUUID();

        Project project = new Project(0, projectName, "Test description");

        try
        {
            projectDAO.addProject(project);

            String sql = "SELECT project_id FROM project WHERE name = ?";
            int id;

            try (PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, projectName);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());
                    id = result.getInt("project_id");
                }
            }

            // Verify that the project exists before deleting
            assertNotNull(projectDAO.getProject(id));

            projectDAO.deleteProject(id);

            // Verify that the project no longer exists
            assertThrows(IllegalArgumentException.class,
                () -> projectDAO.getProject(id));
        }
        finally
        {
            String sql = "DELETE FROM project WHERE name = ?";

            try (PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, projectName);
                statement.executeUpdate();
            }
        }
    }
    @Test
    void testDeleteNonExistentProject()
    {
        assertThrows(IllegalArgumentException.class,
            () -> projectDAO.deleteProject(-1));
    }
}
