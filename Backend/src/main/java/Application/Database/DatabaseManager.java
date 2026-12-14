package Application.Database;

import Application.Database.InMemory.*;
import Application.Database.Interface.*;
import lombok.Getter;
import org.springframework.stereotype.Repository;

/**
 * The class that manages and delegates database related entities.
 */
@Getter
@Repository
public class DatabaseManager
{
  private final IProjectDAO projectDAO;
  private final IEmployeeDAO employeeDAO;
  private final ISkillDAO skillDAO;
  private final ITrainingDAO trainingDAO;
  private final IAllocationDAO allocationDAO;

  public DatabaseManager()
  {
    projectDAO = new InMemoryProjectDAO();
    employeeDAO = InMemoryEmployeeDAO.getInstance();
    skillDAO = InMemorySkillDAO.getInstance();
    trainingDAO = InMemoryTrainingDAO.getInstance();
    allocationDAO = InMemoryAllocationDAO.getInstance();
  }
}
