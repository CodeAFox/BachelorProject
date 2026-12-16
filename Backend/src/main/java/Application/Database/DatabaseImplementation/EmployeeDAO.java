package Application.Database.DatabaseImplementation;

import Application.Database.DatabaseConnection;
import Application.Database.Interface.IEmployeeDAO;
import Application.Entities.Base.Employee;
import Application.Entities.Base.Role;
import Application.Entities.DTO.EmployeeAuthenticationDTO;
import Application.Exception.NullSavedToDatabaseException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO implements IEmployeeDAO
{
    /**
     * Database implementation for registering an {@link EmployeeAuthenticationDTO}
     * @param employee The {@link EmployeeAuthenticationDTO} to be saved
     * @throws NullSavedToDatabaseException Thrown if the {@link EmployeeAuthenticationDTO} is null
     */
    @Override
    public void addEmployee(EmployeeAuthenticationDTO employee)
        throws NullSavedToDatabaseException
    {
        if (employee == null || employee.getEmployee() == null)
        {
            throw new NullSavedToDatabaseException("Employee");
        }

        String sql = "INSERT INTO employee " +
            "(name, email, position, salary, password_hash, role) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, employee.getEmployee().getName());
            statement.setString(2, employee.getEmail());
            statement.setString(3, employee.getEmployee().getPosition());
            statement.setFloat(4, employee.getEmployee().getSalary());
            statement.setString(5, employee.getPassword());
            statement.setString(6, employee.getEmployee().getRole().name().toLowerCase());

            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not add employee", e);
        }
    }

    /**
     * Database implementation for retrieving an {@link Employee}
     * @param id The ID of the {@link Employee} to be retrieved
     * @return The retrieved {@link Employee}
     */
    @Override
    public Employee getEmployee(int id)
    {
        String sql = "SELECT employee_id, email, name, position, salary, role " +
            "FROM employee WHERE employee_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery())
            {
                if (result.next())
                {
                    return new Employee(
                        result.getInt("employee_id"),
                        result.getString("email"),
                        result.getString("name"),
                        result.getString("position"),
                        result.getFloat("salary"),
                        Role.valueOf(result.getString("role").toUpperCase())
                    );
                }
            }

            throw new IllegalArgumentException("Employee not found");
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not get employee", e);
        }
    }

    /**
     * Database implementation for retrieving all {@link Employee} entities
     * @return The {@link List} of {@link Employee} entities
     */
    @Override
    public List<Employee> getAllEmployees()
    {
        List<Employee> employees = new ArrayList<>();

        String sql = "SELECT employee_id, email, name, position, salary, role FROM employee";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery())
        {
            while (result.next())
            {
                Employee employee = new Employee(
                    result.getInt("employee_id"),
                    result.getString("email"),
                    result.getString("name"),
                    result.getString("position"),
                    result.getFloat("salary"),
                    Role.valueOf(result.getString("role").toUpperCase())
                );

                employees.add(employee);
            }

            return employees;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not get all employees", e);
        }
    }

    /**
     * Database implementation for deleting an {@link Employee}
     * @param id The ID of the {@link Employee} to be deleted
     */
    @Override
    public void deleteEmployee(int id)
    {
        String sql = "DELETE FROM employee WHERE employee_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, id);

            int rowsDeleted = statement.executeUpdate();

            if (rowsDeleted == 0)
            {
                throw new IllegalArgumentException("Employee not found");
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not delete employee", e);
        }
    }

    /**
     * Database implementation for editing an {@link Employee}
     * @param id The ID of the {@link Employee} to be edited
     * @param employee The entity containing the edited information
     * @return The edited {@link Employee}
     */
    @Override
    public Employee editEmployee(int id, Employee employee)
    {
        String sql = "UPDATE employee SET name = ?, position = ?, " +
            "salary = ?, role = ? WHERE employee_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, employee.getName());
            statement.setString(2, employee.getPosition());
            statement.setFloat(3, employee.getSalary());
            statement.setString(4, employee.getRole().name().toLowerCase());
            statement.setInt(5, id);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0)
            {
                throw new IllegalArgumentException("Employee not found");
            }

            return getEmployee(id);
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not edit employee", e);
        }
    }

    /**
     * Database implementation for retrieving an employee by their email
     * @param email The email of the {@link Employee}
     * @return The {@link EmployeeAuthenticationDTO} with a matching email
     */
    @Override
    public EmployeeAuthenticationDTO getEmployeeByEmail(String email)
    {
        String sql = "SELECT * FROM employee WHERE email = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery())
            {
                if (result.next())
                {
                    Employee employee = new Employee(
                        result.getInt("employee_id"),
                        result.getString("email"),
                        result.getString("name"),
                        result.getString("position"),
                        result.getFloat("salary"),
                        Role.valueOf(result.getString("role").toUpperCase())
                    );

                    return new EmployeeAuthenticationDTO(
                        employee,
                        result.getString("email"),
                        result.getString("password_hash")
                    );
                }
            }

            throw new UsernameNotFoundException("Employee not found");
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not get employee by email", e);
        }
    }

}
