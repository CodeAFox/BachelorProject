package Application.Database.InMemory;

import Application.Database.Interface.IEmployeeDAO;
import Application.Entities.Base.Employee;
import Application.Exception.NullSavedToDatabaseException;

import java.util.ArrayList;
import java.util.List;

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

  /**
   * In memory implementation of retrieving an employee
   * @param id The ID of the {@link Employee} to be retrieved from the {@link ArrayList}
   * @return The {@link Employee} retrieved from the {@link ArrayList}
   */
  public Employee getEmployee(int id)
  {
    return employees.get(id);
  }

  /**
   * The in memory implementation of retrieving all {@link Employee} entities
   * @return The {@link List} of {@link Employee} entities
   */
  @Override public List<Employee> getAllEmployees()
  {
    return new ArrayList<>(employees);
  }

  /**
   * The in memory implementation of deleting an {@link Employee}
   * @param id The ID of the {@link Employee} to be deleted
   */
  @Override public void deleteEmployee(int id)
  {
    employees.remove(id);
  }

  /**
   * The in memory implementation for editing an {@link Employee}
   * @param id The ID of the {@link Employee} to be edited
   * @param employee The entity containing the edited information
   * @return The edited {@link Employee}
   */
  @Override public Employee editEmployee(int id, Employee employee)
  {
    return employees.set(id, employee);
  }
}
