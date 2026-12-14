package Application.Database;

import Application.Database.InMemory.InMemorySkillDAO;
import Application.Entities.Base.*;
import Application.Entities.DTO.EmployeeAuthenticationDTO;
import Application.Exception.NullSavedToDatabaseException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.NoSuchElementException;

public class DatabaseManagerTest
{
  private DatabaseManager dbs;
  private Project testProject;
  private Employee testEmployee;
  private EmployeeAuthenticationDTO testEmployeeDTO;
  private Skill testSkill;
  @BeforeEach
  public void setUp()
  {
    dbs = new DatabaseManager();

    // Ensure that no employee is in the database
    while (!dbs.getEmployeeDAO().getAllEmployees().isEmpty())
    {
      dbs.getEmployeeDAO().deleteEmployee(0);
    }

    InMemorySkillDAO.getInstance().resetDatabase();

    testProject = new Project(0,"Test", "This is a test project");
    testEmployee = new Employee(1, "janedoe@gmail.com", "Jane Doe", "test position", 30, Role.EMPLOYEE);
    testEmployeeDTO = new EmployeeAuthenticationDTO(testEmployee, "janedoe@gmail.com", "test");
    testSkill = new Skill(1, "Database management", SkillLevel.LOW);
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
    dbs.getProjectDAO().editProject(0, new Project(0,"test2", "under test"));

    // Assert
    Assertions.assertNotEquals(testProject, dbs.getProjectDAO().getProject(0));
    Assertions.assertEquals(new Project(0,"test2", "under test"), dbs.getProjectDAO().getProject(0));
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
        dbs.getEmployeeDAO().addEmployee(testEmployeeDTO));
  }

  @Test
  public void addedEmployeeCanBeRetrieved()
  {
    // Arrange
    dbs.getEmployeeDAO().addEmployee(testEmployeeDTO);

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
    dbs.getEmployeeDAO().addEmployee(testEmployeeDTO);
    dbs.getEmployeeDAO().addEmployee(new EmployeeAuthenticationDTO(new Employee(2, "johndoe@gmail.com", "John Doe", "Manager", 50.5f, Role.MANAGER), "johndoe@gmail.com", "password"));
    dbs.getEmployeeDAO().addEmployee(new EmployeeAuthenticationDTO(new Employee(3, "testtestington@gmail.con", "Test Testington", "Receptionist", 25, Role.EMPLOYEE), "testtestington@gmail.con", "whyyyyyyy"));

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
    dbs.getEmployeeDAO().addEmployee(testEmployeeDTO);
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
    dbs.getEmployeeDAO().addEmployee(new EmployeeAuthenticationDTO(new Employee(1, "test@gmail.com", "test", "temp position", 4.5f, Role.EMPLOYEE), "test@gmail.com", "testword"));

    // Act
    dbs.getEmployeeDAO().editEmployee(0, testEmployee);

    // Assert
    Assertions.assertEquals(testEmployee.getName(), dbs.getEmployeeDAO().getEmployee(0).getName());
    Assertions.assertEquals(testEmployee.getPosition(), dbs.getEmployeeDAO().getEmployee(0).getPosition());
    Assertions.assertEquals(testEmployee.getSalary(), dbs.getEmployeeDAO().getEmployee(0).getSalary());
  }

  @Test
  public void skillDAOIsNotNull()
  {
    Assertions.assertNotNull(dbs.getSkillDAO());
  }

  @Test
  public void skillCannotBeAddedToNonexistentEmployee()
  {
    Assertions.assertThrows(NoSuchElementException.class, ()->
        dbs.getSkillDAO().addSkillToEmployee(5, testSkill));
  }

  @Test
  public void skillGetsAddedToEmployee()
  {
    // Arrange
    Assertions.assertEquals(0, dbs.getSkillDAO().getAllSkillsForEmployee(2).size());

    // Act
    dbs.getSkillDAO().addSkillToEmployee(2, testSkill);

    // Assert
    Assertions.assertEquals(1, dbs.getSkillDAO().getAllSkillsForEmployee(2).size());
  }

  @Test
  public void sameSkillGetsAddedToEmployee()
  {
    // Act
    dbs.getSkillDAO().addSkillToEmployee(2, testSkill);

    // Assert
    Assertions.assertEquals(new Skill(1, "Database management", SkillLevel.LOW), dbs.getSkillDAO().getSkillForEmployee(2, 1));
  }

  @Test
  public void editingSkillChangesIt()
  {
    // Arrange
    dbs.getSkillDAO().addSkillToEmployee(2, testSkill);

    // Act
    dbs.getSkillDAO().editSkillForEmployee(2, 1, new Skill(1, "Database management", SkillLevel.HIGH));

    // Assert
    Assertions.assertNotEquals(testSkill, dbs.getSkillDAO().getSkillForEmployee(2, 1));
    Assertions.assertEquals(new Skill(1, "Database management", SkillLevel.HIGH), dbs.getSkillDAO().getSkillForEmployee(2, 1));
  }

  @Test
  public void deletingSkillGetsRidOfIt()
  {
    // Arrange
    dbs.getSkillDAO().addSkillToEmployee(2, testSkill);
    Assertions.assertEquals(1, dbs.getSkillDAO().getAllSkillsForEmployee(2).size());

    // Act
    dbs.getSkillDAO().deleteSkillForEmployee(2, 1);

    // Assert
    Assertions.assertEquals(0, dbs.getSkillDAO().getAllSkillsForEmployee(2).size());
  }
}
