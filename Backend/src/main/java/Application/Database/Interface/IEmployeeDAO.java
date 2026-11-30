package Application.Database.Interface;

import Application.Entities.Base.Employee;
import Application.Exception.NullSavedToDatabaseException;

public interface IEmployeeDAO
{
  /**
   * Interface method for saving an employee to the database
   * @param employee The {@link Employee} to be saved
   * @throws NullSavedToDatabaseException thrown if a null entity is attempted to be saved
   */
  void addEmployee(Employee employee) throws NullSavedToDatabaseException;
}
