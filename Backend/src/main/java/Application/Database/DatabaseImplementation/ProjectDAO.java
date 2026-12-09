package Application.Database.DatabaseImplementation;

import Application.Database.DatabaseConnection;
import Application.Database.Interface.IProjectDAO;
import Application.Entities.Base.Project;
import Application.Exception.NullSavedToDatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class ProjectDAO implements IProjectDAO {
    @Override public void addProject(Project project) throws NullSavedToDatabaseException {
        if (project == null){
            throw new NullSavedToDatabaseException("Project");
        }
        String sql = "INSERT INTO PROJECT (name, description) VALUES (?, ?)";
        try(Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
          statement.setString(1, project.getProjectName());
          statement.setString(2, project.getDescription());
          statement.executeUpdate();
        }
        catch (SQLException e){
            throw new RuntimeException("Could not add project", e);
        }

    }

    @Override public Project getProject(int id) {
        return null;
    }

    @Override public List<Project> getAllProjects() {
        return null;
    }

    @Override public void deleteProject(int id) {

    }

    @Override public Project editProject(int id, Project edited) {
        return null;
    }
}
