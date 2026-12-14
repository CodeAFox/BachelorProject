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

    @Override
    public Allocation getAllocationForProjectAndEmployee(
        int employeeId, int projectId)
    {
        return null;
    }

    @Override
    public List<Allocation> getAllAllocationForEmployee(int employeeId)
    {
        return null;
    }

    @Override
    public Allocation editAllocationForEmployee(
        int employeeId, int projectId, Allocation allocation)
    {
        return null;
    }

    @Override
    public void deleteAllocationForEmployee(
        int employeeId, int projectId)
    {

    }
}
