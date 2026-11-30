package Application.Manager;

import Application.Database.DatabaseManager;
import Application.Manager.Interface.IEmployeeManager;
import Application.Manager.Interface.IProjectManager;
import lombok.Getter;

@Getter
public class Manager
{
  private final IProjectManager projectManager;
  private final IEmployeeManager employeeManager;
  private final DatabaseManager dbs;

  public Manager()
  {
    dbs = new DatabaseManager();

    projectManager = new ProjectManager(dbs);
    employeeManager = new EmployeeManager(dbs);
  }
}
