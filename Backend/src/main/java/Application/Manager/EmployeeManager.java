package Application.Manager;

import Application.Database.DatabaseManager;
import Application.Entities.Base.Employee;
import Application.Manager.Interface.IEmployeeManager;

public class EmployeeManager implements IEmployeeManager
{
  private DatabaseManager dbs;

  /**
   * Constructor for {@link EmployeeManager}
   * @param dbs The shared {@link DatabaseManager}
   */
  public EmployeeManager(DatabaseManager dbs)
  {
    this.dbs = dbs;
  }

  /**
   * Implementation of adding an {@link Employee}
   * @param employee The {@link Employee} to be added
   */
  @Override public void addEmployee(Employee employee)
  {
    dbs.getEmployeeDAO().addEmployee(employee);
  }

  /**
   * Implemented method for retrieving a {@link Employee}
   * @param id The ID of the {@link Employee} to be retrieved
   * @return The {@link Employee} retrieved
   */
  @Override public Employee getEmployee(int id)
  {
    return dbs.getEmployeeDAO().getEmployee(id);
  }
}
