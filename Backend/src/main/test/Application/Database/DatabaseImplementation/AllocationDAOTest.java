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
    @Test
    void testAllocationPercentageAboveHundred() throws Exception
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
                101
            );

            RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> allocationDAO.addEmployeeToProject(allocation)
            );

            assertInstanceOf(SQLException.class, exception.getCause());

            SQLException sqlException =
                (SQLException) exception.getCause();

            assertEquals("23514", sqlException.getSQLState());
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testAllocationPercentageBelowOne() throws Exception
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
                0
            );

            RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> allocationDAO.addEmployeeToProject(allocation)
            );

            assertInstanceOf(SQLException.class, exception.getCause());

            SQLException sqlException =
                (SQLException) exception.getCause();

            assertEquals("23514", sqlException.getSQLState());
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testInvalidAllocationDateRange() throws Exception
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
                LocalDate.of(2027, 1, 31),
                LocalDate.of(2026, 12, 1),
                50
            );

            RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> allocationDAO.addEmployeeToProject(allocation)
            );

            assertInstanceOf(SQLException.class, exception.getCause());

            SQLException sqlException =
                (SQLException) exception.getCause();

            assertEquals("23514", sqlException.getSQLState());
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testGetAllocationForProjectAndEmployee() throws Exception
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

            Allocation retrievedAllocation =
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId);

            assertNotNull(retrievedAllocation);
            assertTrue(retrievedAllocation.getAllocationId() > 0);

            assertEquals(employeeId, retrievedAllocation.getEmployeeId());
            assertEquals(projectId, retrievedAllocation.getProjectId());
            assertEquals(startDate, retrievedAllocation.getStartDate());
            assertEquals(endDate, retrievedAllocation.getEndDate());
            assertEquals(50, retrievedAllocation.getAllocationPercentage());
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testGetNonExistentAllocation() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String projectName = "Test Project-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);
            int projectId = createTestProject(projectName);

            assertThrows(
                IllegalArgumentException.class,
                () -> allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId)
            );
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testGetAllAllocationForEmployee() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        String projectName1 = "Test Project-" + UUID.randomUUID();
        String projectName2 = "Test Project-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);
            int projectId1 = createTestProject(projectName1);
            int projectId2 = createTestProject(projectName2);

            Allocation allocation1 = new Allocation(
                employeeId,
                projectId1,
                0,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 31),
                40
            );

            Allocation allocation2 = new Allocation(
                employeeId,
                projectId2,
                0,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 2, 28),
                30
            );

            allocationDAO.addEmployeeToProject(allocation1);
            allocationDAO.addEmployeeToProject(allocation2);

            List<Allocation> allocations =
                allocationDAO.getAllAllocationForEmployee(employeeId);

            assertNotNull(allocations);
            assertEquals(2, allocations.size());

            assertTrue(allocations.stream().anyMatch(allocation ->
                allocation.getProjectId() == projectId1 &&
                    allocation.getAllocationPercentage() == 40));

            assertTrue(allocations.stream().anyMatch(allocation ->
                allocation.getProjectId() == projectId2 &&
                    allocation.getAllocationPercentage() == 30));

            assertTrue(allocations.stream().allMatch(allocation ->
                allocation.getEmployeeId() == employeeId));
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName1);
            deleteTestProject(projectName2);
        }
    }
    @Test
    void testGetAllAllocationForEmployeeWithNoAllocations() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        try
        {
            int employeeId = createTestEmployee(email);

            List<Allocation> allocations =
                allocationDAO.getAllAllocationForEmployee(employeeId);

            assertNotNull(allocations);
            assertTrue(allocations.isEmpty());
        }
        finally
        {
            deleteTestEmployee(email);
        }
    }
    @Test
    void testAllocationsAreSeparatedByEmployee() throws Exception
    {
        String email1 = "test-" + UUID.randomUUID() + "@example.com";
        String email2 = "test-" + UUID.randomUUID() + "@example.com";
        String projectName = "Test Project-" + UUID.randomUUID();

        try
        {
            int employeeId1 = createTestEmployee(email1);
            int employeeId2 = createTestEmployee(email2);
            int projectId = createTestProject(projectName);

            Allocation allocation1 = new Allocation(
                employeeId1,
                projectId,
                0,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 31),
                40
            );

            Allocation allocation2 = new Allocation(
                employeeId2,
                projectId,
                0,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 31),
                70
            );

            allocationDAO.addEmployeeToProject(allocation1);
            allocationDAO.addEmployeeToProject(allocation2);

            List<Allocation> allocations1 =
                allocationDAO.getAllAllocationForEmployee(employeeId1);

            List<Allocation> allocations2 =
                allocationDAO.getAllAllocationForEmployee(employeeId2);

            assertEquals(1, allocations1.size());
            assertEquals(1, allocations2.size());

            assertEquals(employeeId1,
                allocations1.get(0).getEmployeeId());

            assertEquals(employeeId2,
                allocations2.get(0).getEmployeeId());

            assertEquals(40,
                allocations1.get(0).getAllocationPercentage());

            assertEquals(70,
                allocations2.get(0).getAllocationPercentage());

            assertNotEquals(
                allocations1.get(0).getAllocationId(),
                allocations2.get(0).getAllocationId()
            );
        }
        finally
        {
            deleteTestEmployee(email1);
            deleteTestEmployee(email2);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testEditAllocationForEmployee() throws Exception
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
                40
            );

            allocationDAO.addEmployeeToProject(allocation);

            Allocation original =
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId);

            LocalDate newStartDate = LocalDate.of(2027, 1, 1);
            LocalDate newEndDate = LocalDate.of(2027, 3, 31);

            Allocation editedAllocation = new Allocation(
                employeeId,
                projectId,
                original.getAllocationId(),
                newStartDate,
                newEndDate,
                70
            );

            Allocation updated =
                allocationDAO.editAllocationForEmployee(
                    employeeId, projectId, editedAllocation);

            assertEquals(original.getAllocationId(),
                updated.getAllocationId());

            assertEquals(employeeId, updated.getEmployeeId());
            assertEquals(projectId, updated.getProjectId());
            assertEquals(newStartDate, updated.getStartDate());
            assertEquals(newEndDate, updated.getEndDate());
            assertEquals(70, updated.getAllocationPercentage());

            Allocation savedAllocation =
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId);

            assertEquals(updated, savedAllocation);
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testEditNonExistentAllocation() throws Exception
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

            assertThrows(
                IllegalArgumentException.class,
                () -> allocationDAO.editAllocationForEmployee(
                    employeeId, projectId, allocation)
            );
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testEditNullAllocation()
    {
        assertThrows(
            IllegalArgumentException.class,
            () -> allocationDAO.editAllocationForEmployee(1, 1, null)
        );
    }
    @Test
    void testEditAllocationWithDifferentEmployeeId() throws Exception
    {
        String email1 = "test-" + UUID.randomUUID() + "@example.com";
        String email2 = "test-" + UUID.randomUUID() + "@example.com";
        String projectName = "Test Project-" + UUID.randomUUID();

        try
        {
            int employeeId1 = createTestEmployee(email1);
            int employeeId2 = createTestEmployee(email2);
            int projectId = createTestProject(projectName);

            Allocation allocation = new Allocation(
                employeeId1,
                projectId,
                0,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 31),
                40
            );

            allocationDAO.addEmployeeToProject(allocation);

            Allocation original =
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId1, projectId);

            Allocation editedAllocation = new Allocation(
                employeeId2,
                projectId,
                original.getAllocationId(),
                original.getStartDate(),
                original.getEndDate(),
                70
            );

            assertThrows(
                IllegalArgumentException.class,
                () -> allocationDAO.editAllocationForEmployee(
                    employeeId1, projectId, editedAllocation)
            );

            assertEquals(original,
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId1, projectId));

            assertTrue(
                allocationDAO.getAllAllocationForEmployee(
                    employeeId2).isEmpty());
        }
        finally
        {
            deleteTestEmployee(email1);
            deleteTestEmployee(email2);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testEditAllocationWithDifferentProjectId() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String projectName1 = "Test Project-" + UUID.randomUUID();
        String projectName2 = "Test Project-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);
            int projectId1 = createTestProject(projectName1);
            int projectId2 = createTestProject(projectName2);

            Allocation allocation = new Allocation(
                employeeId,
                projectId1,
                0,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 31),
                40
            );

            allocationDAO.addEmployeeToProject(allocation);

            Allocation original =
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId1);

            Allocation editedAllocation = new Allocation(
                employeeId,
                projectId2,
                original.getAllocationId(),
                original.getStartDate(),
                original.getEndDate(),
                70
            );

            assertThrows(
                IllegalArgumentException.class,
                () -> allocationDAO.editAllocationForEmployee(
                    employeeId, projectId1, editedAllocation)
            );

            assertEquals(original,
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId1));

            assertThrows(
                IllegalArgumentException.class,
                () -> allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId2)
            );
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName1);
            deleteTestProject(projectName2);
        }
    }
    @Test
    void testEditAllocationWithInvalidPercentage() throws Exception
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
                40
            );

            allocationDAO.addEmployeeToProject(allocation);

            Allocation original =
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId);

            Allocation editedAllocation = new Allocation(
                employeeId,
                projectId,
                original.getAllocationId(),
                original.getStartDate(),
                original.getEndDate(),
                101
            );

            RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> allocationDAO.editAllocationForEmployee(
                    employeeId, projectId, editedAllocation)
            );

            assertInstanceOf(SQLException.class, exception.getCause());

            SQLException sqlException =
                (SQLException) exception.getCause();

            assertEquals("23514", sqlException.getSQLState());

            assertEquals(original,
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId));
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testEditAllocationWithInvalidDateRange() throws Exception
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
                40
            );

            allocationDAO.addEmployeeToProject(allocation);

            Allocation original =
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId);

            Allocation editedAllocation = new Allocation(
                employeeId,
                projectId,
                original.getAllocationId(),
                LocalDate.of(2027, 3, 31),
                LocalDate.of(2027, 1, 1),
                50
            );

            RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> allocationDAO.editAllocationForEmployee(
                    employeeId, projectId, editedAllocation)
            );

            assertInstanceOf(SQLException.class, exception.getCause());

            SQLException sqlException =
                (SQLException) exception.getCause();

            assertEquals("23514", sqlException.getSQLState());

            assertEquals(original,
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId));
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testDeleteAllocationForEmployee() throws Exception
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

            assertNotNull(
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId));

            allocationDAO.deleteAllocationForEmployee(
                employeeId, projectId);

            assertThrows(
                IllegalArgumentException.class,
                () -> allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId)
            );

            assertTrue(
                allocationDAO.getAllAllocationForEmployee(
                    employeeId).isEmpty());

            assertNotNull(employeeDAO.getEmployee(employeeId));
            assertNotNull(projectDAO.getProject(projectId));
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testDeleteNonExistentAllocation() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String projectName = "Test Project-" + UUID.randomUUID();

        try
        {
            int employeeId = createTestEmployee(email);
            int projectId = createTestProject(projectName);

            assertThrows(
                IllegalArgumentException.class,
                () -> allocationDAO.deleteAllocationForEmployee(
                    employeeId, projectId)
            );
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testDeletingAllocationDoesNotAffectOtherEmployees()
        throws Exception
    {
        String email1 = "test-" + UUID.randomUUID() + "@example.com";
        String email2 = "test-" + UUID.randomUUID() + "@example.com";
        String projectName = "Test Project-" + UUID.randomUUID();

        try
        {
            int employeeId1 = createTestEmployee(email1);
            int employeeId2 = createTestEmployee(email2);
            int projectId = createTestProject(projectName);

            Allocation allocation1 = new Allocation(
                employeeId1,
                projectId,
                0,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 31),
                40
            );

            Allocation allocation2 = new Allocation(
                employeeId2,
                projectId,
                0,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 31),
                60
            );

            allocationDAO.addEmployeeToProject(allocation1);
            allocationDAO.addEmployeeToProject(allocation2);

            allocationDAO.deleteAllocationForEmployee(
                employeeId1, projectId);

            assertTrue(
                allocationDAO.getAllAllocationForEmployee(
                    employeeId1).isEmpty());

            Allocation remainingAllocation =
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId2, projectId);

            assertEquals(employeeId2,
                remainingAllocation.getEmployeeId());

            assertEquals(60,
                remainingAllocation.getAllocationPercentage());
        }
        finally
        {
            deleteTestEmployee(email1);
            deleteTestEmployee(email2);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testDeletingEmployeeRemovesAllocation() throws Exception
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

            assertNotNull(
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId));

            employeeDAO.deleteEmployee(employeeId);

            assertTrue(
                allocationDAO.getAllAllocationForEmployee(
                    employeeId).isEmpty());

            assertThrows(
                IllegalArgumentException.class,
                () -> allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId)
            );

            assertNotNull(projectDAO.getProject(projectId));
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testDeletingProjectRemovesAllocation() throws Exception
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

            assertNotNull(
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId));

            projectDAO.deleteProject(projectId);

            assertTrue(
                allocationDAO.getAllAllocationForEmployee(
                    employeeId).isEmpty());

            assertThrows(
                IllegalArgumentException.class,
                () -> allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId)
            );

            assertNotNull(employeeDAO.getEmployee(employeeId));
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
    @Test
    void testSingleDayAllocation() throws Exception
    {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        String projectName = "Test Project-" + UUID.randomUUID();

        LocalDate allocationDate = LocalDate.of(2027, 1, 15);

        try
        {
            int employeeId = createTestEmployee(email);
            int projectId = createTestProject(projectName);

            Allocation allocation = new Allocation(
                employeeId,
                projectId,
                0,
                allocationDate,
                allocationDate,
                50
            );

            assertDoesNotThrow(
                () -> allocationDAO.addEmployeeToProject(allocation));

            Allocation savedAllocation =
                allocationDAO.getAllocationForProjectAndEmployee(
                    employeeId, projectId);

            assertEquals(allocationDate, savedAllocation.getStartDate());
            assertEquals(allocationDate, savedAllocation.getEndDate());
        }
        finally
        {
            deleteTestEmployee(email);
            deleteTestProject(projectName);
        }
    }
}
