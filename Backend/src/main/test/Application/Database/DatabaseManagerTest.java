package Application.Database;

import Application.Entities.Base.Employee;
import Application.Entities.Base.Project;
import Application.Exception.NullSavedToDatabaseException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.util.Assert;

import java.util.ArrayList;

public class DatabaseManagerTest
{
  private DatabaseManager dbs;
  private Project testProject;
  private Employee testEmployee;
  @BeforeEach
  public void setUp()
  {
    dbs = new DatabaseManager();

    testProject = new Project("Test", "This is a test project");
    testEmployee = new Employee("Jane Doe", "test position", 30);
  }

  // Tests for Project
  @Test
  public void databaseManagerIsNotNull()
  {
    Assertions.assertNotNull(dbs);
  }
  @Test
  public void projectDAOIsNotNull()
  {
    Assertions.assertNotNull(dbs.getProjectDAO());
  }

  @Test
  public void addingNullAsProjectThrowsError()
  {
    Assertions.assertThrows(NullSavedToDatabaseException.class, ()->
        dbs.getProjectDAO().addProject(null));
  }

  @Test
  public void addingOneProjectIsPossible()
  {
    Assertions.assertDoesNotThrow(() ->
        dbs.getProjectDAO().addProject(testProject)
        );
  }

  @Test
  public void cannotGetNonexistentProject()
  {
    Assertions.assertThrows(IndexOutOfBoundsException.class, ()->
        dbs.getProjectDAO().getProject(-1)
        );
  }

  @Test
  public void gettingExistingProjectReturnsSame()
  {
    // Arrange
    dbs.getProjectDAO().addProject(new Project(testProject));

    // Assert
    Assertions.assertEquals(dbs.getProjectDAO().getProject(0), testProject);
  }

  @Test
  public void canGetEmptyListOfProjects()
  {
    Assertions.assertEquals(dbs.getProjectDAO().getAllProjects(), new ArrayList<Project>());
  }

  @Test
  public void addingProjectReturnsNonEmptyList()
  {
    // Arrange
    dbs.getProjectDAO().addProject(testProject);

    // Assert
    Assertions.assertEquals(1, dbs.getProjectDAO().getAllProjects().size());
  }

  @Test
  public void cannotDeleteNonExistentProject()
  {
    Assertions.assertThrows(IndexOutOfBoundsException.class, ()->
        dbs.getProjectDAO().deleteProject(-1));
  }

  @Test
  public void deleteAddedProject()
  {
    // Arrange
    dbs.getProjectDAO().addProject(testProject);
    Assertions.assertEquals(1, dbs.getProjectDAO().getAllProjects().size());

    // Act
    dbs.getProjectDAO().deleteProject(0);

    // Assert
    Assertions.assertEquals(0, dbs.getProjectDAO().getAllProjects().size());
  }

  @Test
  public void canDeleteFromMultipleProjects()
  {
    // Arrange
    dbs.getProjectDAO().addProject(testProject);
    dbs.getProjectDAO().addProject(testProject);
    dbs.getProjectDAO().addProject(testProject);
    Assertions.assertEquals(3, dbs.getProjectDAO().getAllProjects().size());

    // Act
    dbs.getProjectDAO().deleteProject(1);

    // Assert
    Assertions.assertEquals(2, dbs.getProjectDAO().getAllProjects().size());
  }

  @Test
  public void cannotEditNonexistentProject()
  {
    Assertions.assertThrows(IndexOutOfBoundsException.class, ()->
        dbs.getProjectDAO().editProject(-1, testProject));
  }

  @Test
  public void editingProjectEditsIt()
  {
    // Arrange
    dbs.getProjectDAO().addProject(testProject);
    Assertions.assertEquals(testProject, dbs.getProjectDAO().getProject(0));

    // Act
    dbs.getProjectDAO().editProject(0, new Project("test2", "under test"));

    // Assert
    Assertions.assertNotEquals(testProject, dbs.getProjectDAO().getProject(0));
    Assertions.assertEquals(new Project("test2", "under test"), dbs.getProjectDAO().getProject(0));
  }

  @Test
  public void employeeDAOIsNotNull()
  {
    Assertions.assertNotNull(dbs.getEmployeeDAO());
  }

  @Test
  public void addingNullEmployeeThrowsError()
  {
    Assertions.assertThrows(NullSavedToDatabaseException.class, ()->
        dbs.getEmployeeDAO().addEmployee(null));
  }

  @Test
  public void addingEmployeeDoesNotThrowError()
  {
    Assertions.assertDoesNotThrow(()->
        dbs.getEmployeeDAO().addEmployee(testEmployee));
  }

  @Test
  public void addedEmployeeCanBeRetrieved()
  {
    // Arrange
    dbs.getEmployeeDAO().addEmployee(testEmployee);

    //Assert
    Assertions.assertEquals(new Employee(testEmployee), dbs.getEmployeeDAO().getEmployee(0));
  }

  @Test
  public void gettingNonexistentEmployeeThrowsError()
  {
    Assertions.assertThrows(IndexOutOfBoundsException.class, ()->
        dbs.getEmployeeDAO().getEmployee(-1));
  }

  @Test
  public void gettinAllEmployeesReturnsEmptyListIfNoneSaved()
  {
    Assertions.assertEquals(0, dbs.getEmployeeDAO().getAllEmployees().size());
  }

  @Test
  public void gettingAllEmployeesReturnsAllEmployees()
  {
    // Arrange
    dbs.getEmployeeDAO().addEmployee(testEmployee);
    dbs.getEmployeeDAO().addEmployee(new Employee("John Doe", "Manager", 50.5f));
    dbs.getEmployeeDAO().addEmployee(new Employee("Test Testington", "Receptionist", 25));

    //Assert
    Assertions.assertEquals(3, dbs.getEmployeeDAO().getAllEmployees().size());
  }

  @Test
  public void cannotDeleteNonexistentEmployee()
  {
    Assertions.assertThrows(IndexOutOfBoundsException.class, ()->
        dbs.getEmployeeDAO().deleteEmployee(-1));
  }

  @Test
  public void canDeleteAddedEmployee()
  {
    // Arrange
    dbs.getEmployeeDAO().addEmployee(testEmployee);
    Assertions.assertEquals(1, dbs.getEmployeeDAO().getAllEmployees().size());

    // Act
    dbs.getEmployeeDAO().deleteEmployee(0);

    // Assert
    Assertions.assertEquals(0, dbs.getEmployeeDAO().getAllEmployees().size());
  }

  @Test
  public void cannotEditNonexistentEmployee()
  {
    Assertions.assertThrows(IndexOutOfBoundsException.class, ()->
        dbs.getEmployeeDAO().editEmployee(-1, testEmployee));
  }

  @Test
  public void editingEmployeeEditsIt()
  {
    // Arrange
    dbs.getEmployeeDAO().addEmployee(new Employee("test", "temp position", 4.5f));

    // Act
    dbs.getEmployeeDAO().editEmployee(0, testEmployee);
    
    // Assert
    Assertions.assertEquals(testEmployee.getName(), dbs.getEmployeeDAO().getEmployee(0).getName());
    Assertions.assertEquals(testEmployee.getPosition(), dbs.getEmployeeDAO().getEmployee(0).getPosition());
    Assertions.assertEquals(testEmployee.getSalary(), dbs.getEmployeeDAO().getEmployee(0).getSalary());
  }
}
