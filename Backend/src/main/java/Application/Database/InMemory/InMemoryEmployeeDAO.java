package Application.Database.InMemory;

import Application.Database.Interface.IEmployeeDAO;
import Application.Entities.Base.Employee;
import Application.Exception.NullSavedToDatabaseException;

import java.util.ArrayList;

public class InMemoryEmployeeDAO implements IEmployeeDAO
{
  private ArrayList<Employee> employees = new ArrayList<>();
  @Override public void addEmployee(Employee employee)
      throws NullSavedToDatabaseException
  {
    if(employee == null)
    {
      throw new NullSavedToDatabaseException("Employee");
    }
    employees.add(employee);
  }
}
