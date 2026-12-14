package Application.Database.DatabaseImplementation;

import Application.Database.DatabaseConnection;
import Application.Entities.Base.Allocation;
import Application.Entities.Base.Employee;
import Application.Entities.Base.Project;
import Application.Entities.Base.Role;
import Application.Entities.DTO.EmployeeAuthenticationDTO;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class AllocationDAOTest
{
    private Connection connection;
    private AllocationDAO allocationDAO;
    private EmployeeDAO employeeDAO;
    private ProjectDAO projectDAO;

    private int createTestEmployee(String email) throws Exception
    {
        Employee employee = new Employee(
            0,
            email,
            "Test Employee",
            "Software Engineer",
            35000f,
            Role.EMPLOYEE
        );

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String passwordHash = encoder.encode("TestPassword123");

        EmployeeAuthenticationDTO employeeDTO =
            new EmployeeAuthenticationDTO(employee, email, passwordHash);

        employeeDAO.addEmployee(employeeDTO);

        return employeeDAO.getEmployeeByEmail(email)
            .getEmployee().getId();
    }
    private int createTestProject(String projectName) throws Exception
    {
        Project project = new Project(
            0,
            projectName,
            "Test project description"
        );

        projectDAO.addProject(project);

        String sql = "SELECT project_id FROM project WHERE name = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, projectName);

            try (ResultSet result = statement.executeQuery())
            {
                assertTrue(result.next());

                return result.getInt("project_id");
            }
        }
    }
    private void deleteTestEmployee(String email) throws SQLException
    {
        String sql = "DELETE FROM employee WHERE email = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, email);
            statement.executeUpdate();
        }
    }
    private void deleteTestProject(String projectName) throws SQLException
    {
        String sql = "DELETE FROM project WHERE name = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, projectName);
            statement.executeUpdate();
        }
    }

    @BeforeEach
    void setUp() throws SQLException
    {
        connection = DatabaseConnection.getConnection();

        assertEquals("project_management_test_database",
            connection.getCatalog());

        allocationDAO = new AllocationDAO();
        employeeDAO = new EmployeeDAO();
        projectDAO = new ProjectDAO();
    }

    @AfterEach
    void tearDown() throws SQLException
    {
        if (connection != null)
        {
            connection.close();
        }
    }
    @Test
    void testAddEmployeeToProject() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String projectName = "Test Project-" + UUID.randomUUID();

        LocalDate startDate = LocalDate.of(2026, 12, 1);
        LocalDate endDate = LocalDate.of(2027, 1, 31);

        try
        {
            int employeeId = createTestEmployee(email);
            int projectId = createTestProject(projectName);

            Allocation allocation = new Allocation(
                employeeId,
                projectId,
                0,
                startDate,
                endDate,
                50
            );

            allocationDAO.addEmployeeToProject(allocation);

            String sql =
                "SELECT * FROM allocation " +
                    "WHERE employee_id = ? AND project_id = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setInt(1, employeeId);
                statement.setInt(2, projectId);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());

                    assertTrue(result.getInt("allocation_id") > 0);
                    assertEquals(employeeId, result.getInt("employee_id"));
                    assertEquals(projectId, result.getInt("project_id"));

                    assertEquals(startDate,
                        result.getObject("start_date", LocalDate.class));

                    assertEquals(endDate,
                        result.getObject("end_date", LocalDate.class));

                    assertEquals(50,
                        result.getInt("allocation_percentage"));
                }
            }
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testAddNullAllocation()
    {
        assertThrows(IllegalArgumentException.class,
            () -> allocationDAO.addEmployeeToProject(null));
    }
    @Test
    void testAllocateNonExistentEmployee() throws Exception
    {
        String projectName = "Test Project-" + UUID.randomUUID();

        try
        {
            int projectId = createTestProject(projectName);

            Allocation allocation = new Allocation(
                -1,
                projectId,
                0,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 31),
                50
            );

            RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> allocationDAO.addEmployeeToProject(allocation)
            );

            assertInstanceOf(SQLException.class, exception.getCause());

            SQLException sqlException =
                (SQLException) exception.getCause();

            assertEquals("23503", sqlException.getSQLState());
        }
        finally
        {
            deleteTestProject(projectName);
        }
    }
    @Test
    void testAllocateToNonExistentProject() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        try
        {
            int employeeId = createTestEmployee(email);

            Allocation allocation = new Allocation(
                employeeId,
                -1,
                0,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 31),
                50
            );

            RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> allocationDAO.addEmployeeToProject(allocation)
            );

            assertInstanceOf(SQLException.class, exception.getCause());

            SQLException sqlException =
                (SQLException) exception.getCause();

            assertEquals("23503", sqlException.getSQLState());
        }
        finally
        {
            deleteTestEmployee(email);
        }
    }
    @Test
    void testAddDuplicateAllocation() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String projectName = "Test Project-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);
            int projectId = createTestProject(projectName);

            Allocation allocation = new Allocation(
                employeeId,
                projectId,
                0,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 31),
                50
            );

            allocationDAO.addEmployeeToProject(allocation);

            RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> allocationDAO.addEmployeeToProject(allocation)
            );

            assertInstanceOf(SQLException.class, exception.getCause());

            SQLException sqlException =
                (SQLException) exception.getCause();

            assertEquals("23505", sqlException.getSQLState());

            String sql =
                "SELECT COUNT(*) FROM allocation " +
                    "WHERE employee_id = ? AND project_id = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setInt(1, employeeId);
                statement.setInt(2, projectId);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());
                    assertEquals(1, result.getInt(1));
                }
            }
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
}
