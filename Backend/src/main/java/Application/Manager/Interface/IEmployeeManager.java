package Application.Manager.Interface;

import Application.Entities.Base.Employee;
import Application.Exception.NullSavedToDatabaseException;

public interface IEmployeeManager
{
  /**
   * Interface method for adding an {@link Employee}
   * @param employee The {@link Employee} to be added
   * @throws NullSavedToDatabaseException thrown if a null entity is attempted to be saved
   */
  void addEmployee(Employee employee) throws NullSavedToDatabaseException;
  /**
   * Interface method for retrieving an {@link Employee}
   * @param id The ID of the {@link Employee} to be retrieved
   * @return The {@link Employee} retrieved
   */
  Employee getEmployee(int id);
}
