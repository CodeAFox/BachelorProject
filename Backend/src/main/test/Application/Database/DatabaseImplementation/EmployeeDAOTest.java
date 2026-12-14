package Application.Database.DatabaseImplementation;

import Application.Database.DatabaseConnection;
import Application.Entities.Base.Employee;
import Application.Entities.Base.Role;
import Application.Entities.DTO.EmployeeAuthenticationDTO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeDAOTest
{
    private Connection connection;
    private EmployeeDAO employeeDAO;

    @BeforeEach
    void setUp() throws Exception
    {
        connection = DatabaseConnection.getConnection();

        assertEquals("project_management_test_database",
            connection.getCatalog());

        employeeDAO = new EmployeeDAO();
    }

    @AfterEach
    void tearDown() throws Exception
    {
        if (connection != null)
        {
            connection.close();
        }
    }

    @Test
    void testAddEmployee() throws Exception
    {
        String email = "test-" + java.util.UUID.randomUUID()
            + "@example.com";
        Employee employee = new Employee(
            0,
            email,
            "Test Employee",
            "Software Engineer",
            35000.0f,
            Role.EMPLOYEE
        );

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String passwordHash = encoder.encode("TestPassword123");

        EmployeeAuthenticationDTO employeeDTO =
            new EmployeeAuthenticationDTO(
                employee,
                email,
                passwordHash
            );

        try
        {
            employeeDAO.addEmployee(employeeDTO);

            String sql = "SELECT * FROM employee WHERE email = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, email);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());

                    assertTrue(result.getInt("employee_id") > 0);
                    assertEquals(employee.getName(),
                        result.getString("name"));
                    assertEquals(employee.getPosition(),
                        result.getString("position"));
                    assertEquals(employee.getSalary(),
                        result.getFloat("salary"), 0.01f);
                    assertEquals(email,
                        result.getString("email"));
                    assertEquals(passwordHash,
                        result.getString("password_hash"));
                    assertEquals("employee",
                        result.getString("role"));
                    assertNotEquals("TestPassword123",
                        result.getString("password_hash"));

                    assertTrue(encoder.matches("TestPassword123",
                        result.getString("password_hash")));
                }
            }
        }
        finally
        {
            String sql = "DELETE FROM employee WHERE email = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, email);
                statement.executeUpdate();
            }
        }
    }
    @Test
    void testGetEmployee() throws Exception
    {
        String email = "test-" + java.util.UUID.randomUUID()
            + "@example.com";
        Employee employee = new Employee(
            0,
            email,
            "Test Employee",
            "Software Engineer",
            35000.0f,
            Role.EMPLOYEE
        );

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        EmployeeAuthenticationDTO employeeDTO =
            new EmployeeAuthenticationDTO(
                employee,
                email,
                encoder.encode("TestPassword123")
            );

        try
        {
            employeeDAO.addEmployee(employeeDTO);

            int employeeId;

            String sql = "SELECT employee_id FROM employee WHERE email = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, email);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());
                    employeeId = result.getInt("employee_id");
                }
            }

            Employee retrievedEmployee = employeeDAO.getEmployee(employeeId);

            assertNotNull(retrievedEmployee);
            assertEquals(employeeId, retrievedEmployee.getId());
            assertEquals(employee.getName(), retrievedEmployee.getName());
            assertEquals(employee.getEmail(), retrievedEmployee.getEmail());
            assertEquals(employee.getPosition(), retrievedEmployee.getPosition());
            assertEquals(employee.getSalary(), retrievedEmployee.getSalary(), 0.01f);
            assertEquals(employee.getRole(), retrievedEmployee.getRole());
        }
        finally
        {
            String sql = "DELETE FROM employee WHERE email = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, email);
                statement.executeUpdate();
            }
        }
    }
    @Test
    void testGetNonExistentEmployee()
    {
        assertThrows(IllegalArgumentException.class,
            () -> employeeDAO.getEmployee(-1));
    }
    @Test
    void testGetAllEmployees() throws Exception
    {
        String email1 = "test-" + java.util.UUID.randomUUID()
            + "@example.com";
        Employee employee1 = new Employee(
            0,
            email1,
            "Test Employee One",
            "Software Engineer",
            35000.0f,
            Role.EMPLOYEE
        );
        String email2 = "test-" + java.util.UUID.randomUUID()
            + "@example.com";
        Employee employee2 = new Employee(
            0,
            email2,
            "Test Employee Two",
            "Project Manager",
            45000.0f,
            Role.MANAGER
        );

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        EmployeeAuthenticationDTO dto1 =
            new EmployeeAuthenticationDTO(
                employee1,
                email1,
                encoder.encode("TestPassword123")
            );

        EmployeeAuthenticationDTO dto2 =
            new EmployeeAuthenticationDTO(
                employee2,
                email2,
                encoder.encode("TestPassword456")
            );

        try
        {
            int initialSize = employeeDAO.getAllEmployees().size();

            employeeDAO.addEmployee(dto1);
            employeeDAO.addEmployee(dto2);

            List<Employee> employees = employeeDAO.getAllEmployees();

            assertEquals(initialSize + 2, employees.size());

            assertTrue(employees.stream().anyMatch(e ->
                e.getName().equals(employee1.getName()) &&
                    e.getPosition().equals(employee1.getPosition()) &&
                    e.getSalary() == employee1.getSalary() &&
                    e.getRole() == Role.EMPLOYEE));

            assertTrue(employees.stream().anyMatch(e ->
                e.getName().equals(employee2.getName()) &&
                    e.getPosition().equals(employee2.getPosition()) &&
                    e.getSalary() == employee2.getSalary() &&
                    e.getRole() == Role.MANAGER));
        }
        finally
        {
            String sql = "DELETE FROM employee WHERE email IN (?, ?)";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, email1);
                statement.setString(2, email2);
                statement.executeUpdate();
            }
        }
    }
    @Test
    void testEditEmployee() throws Exception
    {
        String email = "test-" + java.util.UUID.randomUUID()
            + "@example.com";
        Employee employee = new Employee(
            0,
            email,
            "Test Employee",
            "Software Engineer",
            35000.0f,
            Role.EMPLOYEE
        );

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String passwordHash = encoder.encode("TestPassword123");

        EmployeeAuthenticationDTO employeeDTO =
            new EmployeeAuthenticationDTO(
                employee,
                email,
                passwordHash
            );

        try
        {
            employeeDAO.addEmployee(employeeDTO);

            int employeeId;

            String sql = "SELECT employee_id FROM employee WHERE email = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, email);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());
                    employeeId = result.getInt("employee_id");
                }
            }

            Employee editedEmployee = new Employee(
                employeeId,
                email,
                "Updated Employee",
                "Project Manager",
                45000.0f,
                Role.MANAGER
            );

            Employee result = employeeDAO.editEmployee(
                employeeId, editedEmployee);

            assertNotNull(result);
            assertEquals(employeeId, result.getId());
            assertEquals(editedEmployee.getName(), result.getName());
            assertEquals(editedEmployee.getPosition(), result.getPosition());
            assertEquals(editedEmployee.getSalary(), result.getSalary(), 0.01f);
            assertEquals(editedEmployee.getRole(), result.getRole());

            String checkSql = "SELECT email, password_hash FROM employee " +
                "WHERE employee_id = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(checkSql))
            {
                statement.setInt(1, employeeId);

                try (ResultSet stored = statement.executeQuery())
                {
                    assertTrue(stored.next());
                    assertEquals(email, stored.getString("email"));
                    assertEquals(passwordHash, stored.getString("password_hash"));
                }
            }
        }
        finally
        {
            String sql = "DELETE FROM employee WHERE email = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, email);
                statement.executeUpdate();
            }
        }
    }
    @Test
    void testEditNonExistentEmployee()
    {
        Employee employee = new Employee(
            -1,
            "dummyemail@example.com",
            "Test Employee",
            "Software Engineer",
            35000.0f,
            Role.EMPLOYEE
        );

        assertThrows(IllegalArgumentException.class,
            () -> employeeDAO.editEmployee(-1, employee));
    }
    @Test
    void testDeleteEmployee() throws Exception
    {
        String email = "test-" + java.util.UUID.randomUUID()
            + "@example.com";
        Employee employee = new Employee(
            0,
            email,
            "Test Employee",
            "Software Engineer",
            35000.0f,
            Role.EMPLOYEE
        );

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        EmployeeAuthenticationDTO employeeDTO =
            new EmployeeAuthenticationDTO(
                employee,
                email,
                encoder.encode("TestPassword123")
            );

        try
        {
            employeeDAO.addEmployee(employeeDTO);

            int employeeId;

            String sql = "SELECT employee_id FROM employee WHERE email = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, email);

                try (ResultSet result = statement.executeQuery())
                {
                    assertTrue(result.next());
                    employeeId = result.getInt("employee_id");
                }
            }

            assertNotNull(employeeDAO.getEmployee(employeeId));

            employeeDAO.deleteEmployee(employeeId);

            assertThrows(IllegalArgumentException.class,
                () -> employeeDAO.getEmployee(employeeId));
        }
        finally
        {
            String sql = "DELETE FROM employee WHERE email = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, email);
                statement.executeUpdate();
            }
        }
    }
    @Test
    void testDeleteNonExistentEmployee()
    {
        assertThrows(IllegalArgumentException.class,
            () -> employeeDAO.deleteEmployee(-1));
    }
    @Test
    void testGetEmployeeByEmail() throws Exception
    {
        String email = "test-" + java.util.UUID.randomUUID()
            + "@example.com";
        Employee employee = new Employee(
            0,
            email,
            "Test Employee",
            "Software Engineer",
            35000.0f,
            Role.EMPLOYEE
        );

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String passwordHash = encoder.encode("TestPassword123");

        EmployeeAuthenticationDTO employeeDTO =
            new EmployeeAuthenticationDTO(
                employee,
                email,
                passwordHash
            );

        try
        {
            employeeDAO.addEmployee(employeeDTO);

            EmployeeAuthenticationDTO result =
                employeeDAO.getEmployeeByEmail(email);

            assertNotNull(result);
            assertNotNull(result.getEmployee());

            assertTrue(result.getEmployee().getId() > 0);

            assertEquals(employee.getName(),
                result.getEmployee().getName());

            assertEquals(email, result.getEmployee().getEmail());

            assertEquals(employee.getPosition(),
                result.getEmployee().getPosition());

            assertEquals(employee.getSalary(),
                result.getEmployee().getSalary(), 0.01f);

            assertEquals(employee.getRole(),
                result.getEmployee().getRole());

            assertEquals(email, result.getEmail());

            assertEquals(passwordHash, result.getPassword());

            assertTrue(encoder.matches(
                "TestPassword123", result.getPassword()));
        }
        finally
        {
            String sql = "DELETE FROM employee WHERE email = ?";

            try (PreparedStatement statement =
                connection.prepareStatement(sql))
            {
                statement.setString(1, email);
                statement.executeUpdate();
            }
        }
    }
    @Test
    void testGetEmployeeByNonExistentEmail()
    {
        String email = "nonexistent-" + java.util.UUID.randomUUID()
            + "@example.com";

        assertThrows(UsernameNotFoundException.class,
            () -> employeeDAO.getEmployeeByEmail(email));
    }
}
