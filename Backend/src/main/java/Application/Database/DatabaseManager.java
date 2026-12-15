package Application.Database;

import Application.Database.DatabaseImplementation.*;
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
    projectDAO = new ProjectDAO();
    employeeDAO = new EmployeeDAO();
    skillDAO = new SkillDAO();
    trainingDAO = new TrainingDAO();
    allocationDAO = new AllocationDAO();
  }
}
