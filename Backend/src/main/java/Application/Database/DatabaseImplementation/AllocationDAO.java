package Application.Database.DatabaseImplementation;

import Application.Database.DatabaseConnection;
import Application.Database.Interface.IAllocationDAO;
import Application.Entities.Base.Allocation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AllocationDAO implements IAllocationDAO
{
    /**
     * Database implementation for allocating an {@link Application.Entities.Base.Employee} to a {@link Application.Entities.Base.Project}
     * @param allocation The entity containing details relating to {@link Allocation}
     */
    @Override
    public void addEmployeeToProject(Allocation allocation)
    {
        if (allocation == null)
        {
            throw new IllegalArgumentException("Allocation cannot be null");
        }

        String sql =
            "INSERT INTO allocation " +
                "(employee_id, project_id, start_date, end_date, allocation_percentage) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, allocation.getEmployeeId());
            statement.setInt(2, allocation.getProjectId());
            statement.setObject(3, allocation.getStartDate());
            statement.setObject(4, allocation.getEndDate());
            statement.setInt(5, allocation.getAllocationPercentage());

            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not add employee to project", e);
        }
    }

    /**
     * Database implementation for retrieving an {@link Allocation}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
     * @param projectId The ID of the {@link Application.Entities.Base.Project}
     * @return The {@link Allocation} retrieved
     */
    @Override
    public Allocation getAllocationForProjectAndEmployee(
        int employeeId, int projectId)
    {
        String sql = "SELECT * FROM allocation " +
            "WHERE employee_id = ? AND project_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, employeeId);
            statement.setInt(2, projectId);

            try (ResultSet result = statement.executeQuery())
            {
                if (result.next())
                {
                    return new Allocation(
                        result.getInt("employee_id"),
                        result.getInt("project_id"),
                        result.getInt("allocation_id"),
                        result.getObject("start_date", LocalDate.class),
                        result.getObject("end_date", LocalDate.class),
                        result.getInt("allocation_percentage")
                    );
                }
            }

            throw new IllegalArgumentException("Allocation not found");
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not get allocation", e);
        }
    }

    /**
     * Database implementation for retrieving all associated {@link Allocation} for an {@link Application.Entities.Base.Employee}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
     * @return The {@link List} of {@link Allocation} entities
     */
    @Override
    public List<Allocation> getAllAllocationForEmployee(int employeeId)
    {
        List<Allocation> allocations = new ArrayList<>();

        String sql = "SELECT * FROM allocation WHERE employee_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, employeeId);

            try (ResultSet result = statement.executeQuery())
            {
                while (result.next())
                {
                    allocations.add(new Allocation(
                        result.getInt("employee_id"),
                        result.getInt("project_id"),
                        result.getInt("allocation_id"),
                        result.getObject("start_date", LocalDate.class),
                        result.getObject("end_date", LocalDate.class),
                        result.getInt("allocation_percentage")
                    ));
                }
            }

            return allocations;
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                "Could not get allocations for employee", e);
        }
    }

    /**
     * Database implementation for editing an {@link Allocation}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
     * @param projectId The ID of the {@link Application.Entities.Base.Project}
     * @param allocation The {@link Allocation} with the updated information
     * @return The edited {@link Allocation}
     */
    @Override
    public Allocation editAllocationForEmployee(
        int employeeId, int projectId, Allocation allocation)
    {
        if (allocation == null)
        {
            throw new IllegalArgumentException("Allocation cannot be null");
        }

        if (allocation.getEmployeeId() != employeeId ||
            allocation.getProjectId() != projectId)
        {
            throw new IllegalArgumentException(
                "Employee ID and project ID cannot be changed");
        }

        String sql = "UPDATE allocation SET " +
            "start_date = ?, end_date = ?, allocation_percentage = ? " +
            "WHERE employee_id = ? AND project_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setObject(1, allocation.getStartDate());
            statement.setObject(2, allocation.getEndDate());
            statement.setInt(3, allocation.getAllocationPercentage());
            statement.setInt(4, employeeId);
            statement.setInt(5, projectId);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0)
            {
                throw new IllegalArgumentException("Allocation not found");
            }

            return getAllocationForProjectAndEmployee(employeeId, projectId);
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not edit allocation", e);
        }
    }

    /**
     * Database implementation for deleting an {@link Allocation}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
     * @param projectId The ID of the {@link Application.Entities.Base.Project}
     */
    @Override
    public void deleteAllocationForEmployee(int employeeId, int projectId)
    {
        String sql = "DELETE FROM allocation " +
            "WHERE employee_id = ? AND project_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, employeeId);
            statement.setInt(2, projectId);

            int rowsDeleted = statement.executeUpdate();

            if (rowsDeleted == 0)
            {
                throw new IllegalArgumentException("Allocation not found");
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not delete allocation", e);
        }
    }
}
