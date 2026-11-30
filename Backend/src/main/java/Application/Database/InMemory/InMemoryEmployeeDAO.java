package Application.Database.InMemory;

import Application.Database.Interface.IEmployeeDAO;
import Application.Entities.Base.Employee;
import Application.Exception.NullSavedToDatabaseException;

import java.util.ArrayList;

public class InMemoryEmployeeDAO implements IEmployeeDAO
{
  private ArrayList<Employee> employees = new ArrayList<>();

  /**
   * In memory implementation of add employee. Adds an {@link Employee} to the {@link ArrayList}
   * @param employee The {@link Employee} to be saved
   * @throws NullSavedToDatabaseException thrown if a null entity is attempted to be saved to the database
   */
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
