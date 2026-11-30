package Application.Manager.Interface;

import Application.Entities.Base.Employee;
import Application.Exception.NullSavedToDatabaseException;

public interface IEmployeeManager
{
  void addEmployee(Employee employee) throws NullSavedToDatabaseException;
}
