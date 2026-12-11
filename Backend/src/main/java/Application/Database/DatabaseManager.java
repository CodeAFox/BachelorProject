package Application.Database;

import Application.Database.InMemory.InMemoryEmployeeDAO;
import Application.Database.InMemory.InMemoryProjectDAO;
import Application.Database.InMemory.InMemorySkillDAO;
import Application.Database.InMemory.InMemoryTrainingDAO;
import Application.Database.Interface.IEmployeeDAO;
import Application.Database.Interface.IProjectDAO;
import Application.Database.Interface.ISkillDAO;
import Application.Database.Interface.ITrainingDAO;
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

  public DatabaseManager()
  {
    projectDAO = new InMemoryProjectDAO();
    employeeDAO = InMemoryEmployeeDAO.getInstance();
    skillDAO = InMemorySkillDAO.getInstance();
    trainingDAO = InMemoryTrainingDAO.getInstance();
  }
}
