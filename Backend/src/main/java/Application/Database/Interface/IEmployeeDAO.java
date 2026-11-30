package Application.Database.Interface;

import Application.Entities.Base.Employee;
import Application.Exception.NullSavedToDatabaseException;

public interface IEmployeeDAO
{
  void addEmployee(Employee employee) throws NullSavedToDatabaseException;
}
