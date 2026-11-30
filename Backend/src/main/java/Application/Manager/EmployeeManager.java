package Application.Manager;

import Application.Database.DatabaseManager;
import Application.Entities.Base.Employee;
import Application.Manager.Interface.IEmployeeManager;

public class EmployeeManager implements IEmployeeManager
{
  private DatabaseManager dbs;
  public EmployeeManager(DatabaseManager dbs)
  {
    this.dbs = dbs;
  }

  @Override public void addEmployee(Employee employee)
  {
    dbs.getEmployeeDAO().addEmployee(employee);
  }
}
