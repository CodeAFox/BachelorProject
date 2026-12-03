package Application.Manager;

import Application.Entities.Base.Employee;
import Application.Entities.Base.Project;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

public class ManagerTest
{
  private Manager manager;
  private Project testProject;
  private Employee testEmployee;
  @BeforeEach
  public void setUp()
  {
    manager = new Manager();
    testProject = new Project("Test", "This is a test project.");
    testEmployee = new Employee("Jane Doe", "Test position", 30);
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
    manager.getProjectManager().addProject(new Project("Test", "This is a test"));
    manager.getProjectManager().addProject(new Project("Holidays", "This is a test"));
    manager.getProjectManager().addProject(new Project("Tessa", "This is a test"));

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
    manager.getProjectManager().addProject(new Project("Test", "This is a test"));
    manager.getProjectManager().addProject(new Project("Holidays", "This is a test"));
    manager.getProjectManager().addProject(new Project("tessa", "This is a test"));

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
        manager.getProjectManager().editProject(0, new Project("test", "under test")));
  }

  @Test
  public void addEmployeeCanBeCalled()
  {
    Assertions.assertDoesNotThrow(()->
        manager.getEmployeeManager().addEmployee(testEmployee));
  }

  @Test
  public void getEmployeeCanBeCalled()
  {
    //Arrange
    manager.getEmployeeManager().addEmployee(testEmployee);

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
    manager.getEmployeeManager().addEmployee(testEmployee);
    manager.getEmployeeManager().addEmployee(new Employee("John Doe", "Manager", 50.5f));

    // Assert
    Assertions.assertEquals(2, manager.getEmployeeManager().getAllEmployees(Optional.empty(), Optional.empty()).size());
  }

  @Test
  public void applyingNameFilterFiltersNamesOnly()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployee);
    manager.getEmployeeManager().addEmployee(new Employee("John Doe", "Manager", 50.5f));
    manager.getEmployeeManager().addEmployee(new Employee("Test Testington", "Doe manager", 23));

    // Assert
    Assertions.assertEquals(1, manager.getEmployeeManager().getAllEmployees(Optional.of("John Doe"), Optional.empty()).size());
  }

  @Test
  public void applyingPositionFilterFiltersPositionOnly()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployee);
    manager.getEmployeeManager().addEmployee(new Employee("John Doe", "Manager", 50.5f));
    manager.getEmployeeManager().addEmployee(new Employee("Test Testington", "Doe Manager", 23));

    // Assert
    Assertions.assertEquals(1, manager.getEmployeeManager().getAllEmployees(Optional.empty(), Optional.of("Doe Manager")).size());
  }

  @Test
  public void applyingPositionAndNameFilterFiltersBoth()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployee);
    manager.getEmployeeManager().addEmployee(new Employee("John Doe", "Manager", 50.5f));
    manager.getEmployeeManager().addEmployee(new Employee("Test Testington", "Doe Manager", 23));

    // Assert
    Assertions.assertEquals(1, manager.getEmployeeManager().getAllEmployees(Optional.of("Doe"), Optional.of("Manager")).size());
  }

  @Test
  public void nameFilterNotCaseSensitive()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployee);
    manager.getEmployeeManager().addEmployee(new Employee("John Doe", "Manager", 50.5f));
    manager.getEmployeeManager().addEmployee(new Employee("Test Testington", "Doe Manager", 23));

    // Assert
    Assertions.assertEquals(1, manager.getEmployeeManager().getAllEmployees(Optional.of("testINgToN"), Optional.empty()).size());
  }

  @Test
  public void positionFilterNotCaseSensitive()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployee);
    manager.getEmployeeManager().addEmployee(new Employee("John Doe", "Manager", 50.5f));
    manager.getEmployeeManager().addEmployee(new Employee("Test Testington", "Doe Manager", 23));

    // Assert
    Assertions.assertEquals(1, manager.getEmployeeManager().getAllEmployees(Optional.empty(), Optional.of("PosITIoN")).size());
  }

  @Test
  public void nameFilterReturnsAllThatContainFilter()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployee);
    manager.getEmployeeManager().addEmployee(new Employee("John Doe", "Manager", 50.5f));
    manager.getEmployeeManager().addEmployee(new Employee("Test Testington", "Doe manager", 23));

    // Assert
    Assertions.assertEquals(2, manager.getEmployeeManager().getAllEmployees(Optional.of("Doe"), Optional.empty()).size());
  }

  @Test
  public void positionFilterReturnsAllThatContainFilter()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployee);
    manager.getEmployeeManager().addEmployee(new Employee("John Doe", "Manager", 50.5f));
    manager.getEmployeeManager().addEmployee(new Employee("Test Testington", "Doe Manager", 23));

    // Assert
    Assertions.assertEquals(2, manager.getEmployeeManager().getAllEmployees(Optional.empty(), Optional.of("Manager")).size());
  }

  @Test
  public void deleteEmployeeCanBeCalled()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployee);

    // Assert
    Assertions.assertDoesNotThrow(()->
        manager.getEmployeeManager().deleteEmployee(0));
  }

  @Test
  public void editEmployeeCanBeCalled()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(new Employee("test", "temp", 20));

    // Assert
    Assertions.assertDoesNotThrow(()->
        manager.getEmployeeManager().editEmployee(0, testEmployee));
  }
}
