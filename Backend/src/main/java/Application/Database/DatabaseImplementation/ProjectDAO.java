package Application.Database.DatabaseImplementation;

import Application.Database.DatabaseConnection;
import Application.Database.Interface.IProjectDAO;
import Application.Entities.Base.Project;
import Application.Exception.NullSavedToDatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProjectDAO implements IProjectDAO {
    /**
     * Database implementation of adding a {@link Project}
     * @param project The {@link Project} that needs to be saved.
     * @throws NullSavedToDatabaseException if the given parameter is null
     */
    @Override
    public void addProject(Project project) throws NullSavedToDatabaseException
    {
        if (project == null)
        {
            throw new NullSavedToDatabaseException("Project");
        }

        String sql = "INSERT INTO project (name, description) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, project.getProjectName());
            statement.setString(2, project.getDescription());

            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not add project", e);
        }
    }

    /**
     * Database implementation of retrieving a {@link Project}
     * @param id The ID of the {@link Project} to be retrieved.
     * @return The retrieved {@link Project}
     */
    @Override
    public Project getProject(int id)
    {
        String sql = "SELECT * FROM project WHERE project_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery())
            {
                if (result.next())
                {
                    return new Project(
                        result.getInt("project_id"),
                        result.getString("name"),
                        result.getString("description")
                    );
                }
            }

            throw new IllegalArgumentException("Project not found");
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not get project", e);
        }
    }

    /**
     * Database implementation for retrieving all {@link Project} entities
     * @return The {@link List} of {@link Project} entities
     */
    @Override
    public List<Project> getAllProjects()
    {
        List<Project> projects = new ArrayList<>();

        String sql = "SELECT * FROM project";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery())
        {
            while (result.next())
            {
                Project project = new Project(
                    result.getInt("project_id"),
                    result.getString("name"),
                    result.getString("description")
                );

                projects.add(project);
            }

            return projects;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not get all projects", e);
        }
    }

    /**
     * Database implementation for deleting a {@link Project}
     * @param id The ID of the {@link Project} to be deleted.
     */
    @Override
    public void deleteProject(int id)
    {
        String sql = "DELETE FROM project WHERE project_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, id);

            int rowsDeleted = statement.executeUpdate();

            if (rowsDeleted == 0)
            {
                throw new IllegalArgumentException("Project not found");
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not delete project", e);
        }
    }

    /**
     * Database implementation for editing a {@link Project}
     * @param id The ID of the {@link Project} to be edited.
     * @param edited The {@link Project} that contains the edited entity.
     * @return The edited {@link Project}
     */
    @Override
    public Project editProject(int id, Project edited)
    {
        String sql = "UPDATE project SET name = ?, description = ? WHERE project_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, edited.getProjectName());
            statement.setString(2, edited.getDescription());
            statement.setInt(3, id);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0)
            {
                throw new IllegalArgumentException("Project not found");
            }

            return getProject(id);
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not edit project", e);
        }
    }
}
