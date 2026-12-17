package Application.Manager;

import Application.Entities.Base.Employee;
import Application.Entities.Base.Project;
import Application.Entities.Base.Role;
import Application.Entities.DTO.EmployeeAuthenticationDTO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

public class ManagerTest
{
  private Manager manager;
  private Project testProject;
  private Employee testEmployee;
  private EmployeeAuthenticationDTO testEmployeeDTO;
  @BeforeEach
  public void setUp()
  {
    manager = new Manager();
    while (!manager.getEmployeeManager().getAllEmployees(Optional.empty(), Optional.empty()).isEmpty())
    {
      manager.getEmployeeManager().deleteEmployee(0);
    }

    testProject = new Project(0,"Test", "This is a test project.");
    testEmployee = new Employee(1, "janedoe@gmail.com", "Jane Doe", "Test position", 30, Role.EMPLOYEE);
    testEmployeeDTO = new EmployeeAuthenticationDTO(testEmployee, "janedoe@gmail.com", "test");
  }

  @Test
  public void addProjectMethodCanBeCalled()
  {
    Assertions.assertDoesNotThrow(() ->
        manager.getProjectManager().addProject(testProject));
  }

  @Test
  public void getProjectMethodCanBeCalled()
  {
    // Arrange
    manager.getProjectManager().addProject(testProject);

    // Assert
    Assertions.assertDoesNotThrow(() ->
        manager.getProjectManager().getProject(0));
  }

  @Test
  public void getAllProjectsMethodCanBeCalled()
  {
    Assertions.assertDoesNotThrow(()->
        manager.getProjectManager().getAllProjects(Optional.empty()));
  }

  @Test
  public void moreThanOneProjectCanBeAdded()
  {
    // Arrange
    manager.getProjectManager().addProject(testProject);
    manager.getProjectManager().addProject(testProject);
    manager.getProjectManager().addProject(testProject);

    // Assert
    Assertions.assertEquals(3, manager.getProjectManager().getAllProjects(Optional.empty()).size());
  }

  @Test
  public void filteringProjectNameReturnsCorrectProjects()
  {
    //Arrange
    manager.getProjectManager().addProject(new Project(0,"Test", "This is a test"));
    manager.getProjectManager().addProject(new Project(0,"Holidays", "This is a test"));
    manager.getProjectManager().addProject(new Project(0,"Tessa", "This is a test"));

    //Assert
    Assertions.assertEquals(2, manager.getProjectManager().getAllProjects(Optional.of("Tes")).size());
    Assertions.assertEquals(1, manager.getProjectManager().getAllProjects(Optional.of("Holidays")).size());
    Assertions.assertEquals(3, manager.getProjectManager().getAllProjects(Optional.of("s")).size());
    Assertions.assertEquals(0, manager.getProjectManager().getAllProjects(Optional.of("hello there")).size());
  }

  @Test
  public void filteringProjectNamesDisregardsCapitalization()
  {
    // Arrange
    manager.getProjectManager().addProject(new Project(0,"Test", "This is a test"));
    manager.getProjectManager().addProject(new Project(0,"Holidays", "This is a test"));
    manager.getProjectManager().addProject(new Project(0,"tessa", "This is a test"));

    // Assert
    Assertions.assertEquals(2, manager.getProjectManager().getAllProjects(Optional.of("tes")).size());
    Assertions.assertEquals(1, manager.getProjectManager().getAllProjects(Optional.of("holidays")).size());
    Assertions.assertEquals(3, manager.getProjectManager().getAllProjects(Optional.of("S")).size());
  }

  @Test
  public void deleteProjectCanBeCalled()
  {
    // Arrange
    manager.getProjectManager().addProject(testProject);

    Assertions.assertDoesNotThrow(()->
        manager.getProjectManager().deleteProject(0));
  }

  @Test
  public void editProjectCanBeCalled()
  {
    // Arrange
    manager.getProjectManager().addProject(testProject);

    // Assert
    Assertions.assertDoesNotThrow(()->
        manager.getProjectManager().editProject(0, new Project(0,"test", "under test")));
  }

  @Test
  public void addEmployeeCanBeCalled()
  {
    Assertions.assertDoesNotThrow(()->
        manager.getEmployeeManager().addEmployee(testEmployeeDTO));
  }

  @Test
  public void getEmployeeCanBeCalled()
  {
    //Arrange
    manager.getEmployeeManager().addEmployee(testEmployeeDTO);

    //Assert
    Assertions.assertDoesNotThrow(()->
        manager.getEmployeeManager().getEmployee(0));
  }

  @Test
  public void canGetEmptyListForAllEmployeesWithNoFilters()
  {
    Assertions.assertEquals(0, manager.getEmployeeManager().getAllEmployees(Optional.empty(), Optional.empty()).size());
  }

  @Test
  public void returnAllEmployeesIfNoFiltersApplied()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployeeDTO);
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(2, "johndoe@gmail.com", "John Doe", "Manager", 50.5f, Role.MANAGER), "johndoe@gmail.com", "testpassword"));

    // Assert
    Assertions.assertEquals(2, manager.getEmployeeManager().getAllEmployees(Optional.empty(), Optional.empty()).size());
  }

  @Test
  public void applyingNameFilterFiltersNamesOnly()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployeeDTO);
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(2, "johndoe@gmail.com", "John Doe", "Manager", 50.5f, Role.MANAGER), "johndoe@gmail.com", "passssssss"));
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(3, "testtestington@gmail.com", "Test Testington", "Doe manager", 23, Role.MANAGER), "testtestington@gmail.com", "gjsehg"));

    // Assert
    Assertions.assertEquals(1, manager.getEmployeeManager().getAllEmployees(Optional.of("John Doe"), Optional.empty()).size());
  }

  @Test
  public void applyingPositionFilterFiltersPositionOnly()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployeeDTO);
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(2, "johndoe@gmail.com", "John Doe", "Manager", 50.5f, Role.MANAGER), "johndoe@gmail.com", "passssssss"));
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(3, "testtestington@gmail.com", "Test Testington", "Doe Manager", 23, Role.MANAGER), "testtestington@gmail.com", "gjsehg"));

    // Assert
    Assertions.assertEquals(1, manager.getEmployeeManager().getAllEmployees(Optional.empty(), Optional.of("Doe Manager")).size());
  }

  @Test
  public void applyingPositionAndNameFilterFiltersBoth()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployeeDTO);
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(2, "johndoe@gmail.com", "John Doe", "Manager", 50.5f, Role.MANAGER), "johndoe@gmail.com", "passssssss"));
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(3, "testtestington@gmail.com", "Test Testington", "Doe Manager", 23, Role.MANAGER), "testtestington@gmail.com", "gjsehg"));

    // Assert
    Assertions.assertEquals(1, manager.getEmployeeManager().getAllEmployees(Optional.of("Doe"), Optional.of("Manager")).size());
  }

  @Test
  public void nameFilterNotCaseSensitive()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployeeDTO);
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(2, "johndoe@gmail.com", "John Doe", "Manager", 50.5f, Role.MANAGER), "johndoe@gmail.com", "passssssss"));
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(3, "testtestington@gmail.com", "Test Testington", "Doe Manager", 23, Role.MANAGER), "testtestington@gmail.com", "gjsehg"));

    // Assert
    Assertions.assertEquals(1, manager.getEmployeeManager().getAllEmployees(Optional.of("testINgToN"), Optional.empty()).size());
  }

  @Test
  public void positionFilterNotCaseSensitive()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployeeDTO);
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(2, "johndoe@gmail.com", "John Doe", "Manager", 50.5f, Role.MANAGER), "johndoe@gmail.com", "passssssss"));
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(3, "testtestington@gmail.com", "Test Testington", "Doe Manager", 23, Role.MANAGER), "testtestington@gmail.com", "gjsehg"));

    // Assert
    Assertions.assertEquals(1, manager.getEmployeeManager().getAllEmployees(Optional.empty(), Optional.of("PosITIoN")).size());
  }

  @Test
  public void nameFilterReturnsAllThatContainFilter()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployeeDTO);
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(2, "johndoe@gmail.com", "John Doe", "Manager", 50.5f, Role.MANAGER), "johndoe@gmail.com", "passssssss"));
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(3, "testtestington@gmail.com", "Test Testington", "Doe manager", 23, Role.MANAGER), "testtestington@gmail.com", "gjsehg"));

    // Assert
    Assertions.assertEquals(2, manager.getEmployeeManager().getAllEmployees(Optional.of("Doe"), Optional.empty()).size());
  }

  @Test
  public void positionFilterReturnsAllThatContainFilter()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployeeDTO);
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(2, "johndoe@gmail.com", "John Doe", "Manager", 50.5f, Role.MANAGER), "johndoe@gmail.com", "passssssss"));
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(3, "testtestington@gmail.com", "Test Testington", "Doe Manager", 23, Role.MANAGER), "testtestington@gmail.com", "gjsehg"));

    // Assert
    Assertions.assertEquals(2, manager.getEmployeeManager().getAllEmployees(Optional.empty(), Optional.of("Manager")).size());
  }

  @Test
  public void deleteEmployeeCanBeCalled()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployeeDTO);

    // Assert
    Assertions.assertDoesNotThrow(()->
        manager.getEmployeeManager().deleteEmployee(0));
  }

  @Test
  public void editEmployeeCanBeCalled()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(1, "test@gmail.com", "test", "temp", 20, Role.EMPLOYEE), "test@gmail.com", "testttt"));

    // Assert
    Assertions.assertDoesNotThrow(()->
        manager.getEmployeeManager().editEmployee(0, testEmployee));
  }
}
