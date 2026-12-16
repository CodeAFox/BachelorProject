package Application.Database.DatabaseImplementation;

import Application.Database.DatabaseConnection;
import Application.Database.Interface.IProjectDAO;
import Application.Entities.Base.Project;
import Application.Exception.NullSavedToDatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.sql.ResultSet;
import java.util.ArrayList;

public class ProjectDAO implements IProjectDAO {
    @Override
    public void addProject(Project project) throws NullSavedToDatabaseException
    {
        if (project == null)
        {
            throw new NullSavedToDatabaseException("Project");
        }

        String sql = "INSERT INTO project (name, description) " +
                "VALUES (?, ?) RETURNING project_id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, project.getProjectName());
            statement.setString(2, project.getDescription());

            try (ResultSet result = statement.executeQuery())
            {
                if (!result.next())
                {
                    throw new SQLException("No project ID returned");
                }

                project.setId(result.getInt("project_id"));
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not add project", e);
        }
    }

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
