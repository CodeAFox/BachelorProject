package Application.Database;

import Application.Database.DatabaseImplementation.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseManagerTest
{
  private DatabaseManager dbs;

  @BeforeEach
  public void setUp()
  {
    dbs = new DatabaseManager();
  }

  @Test
  public void databaseManagerIsNotNull()
  {
    assertNotNull(dbs);
  }

  @Test
  public void projectDAOIsCorrect()
  {
    assertInstanceOf(ProjectDAO.class, dbs.getProjectDAO());
  }

  @Test
  public void employeeDAOIsCorrect()
  {
    assertInstanceOf(EmployeeDAO.class, dbs.getEmployeeDAO());
  }

  @Test
  public void skillDAOIsCorrect()
  {
    assertInstanceOf(SkillDAO.class, dbs.getSkillDAO());
  }

  @Test
  public void trainingDAOIsCorrect()
  {
    assertInstanceOf(TrainingDAO.class, dbs.getTrainingDAO());
  }

  @Test
  public void allocationDAOIsCorrect()
  {
    assertInstanceOf(AllocationDAO.class, dbs.getAllocationDAO());
  }
}