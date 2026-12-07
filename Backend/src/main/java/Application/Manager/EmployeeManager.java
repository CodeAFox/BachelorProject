package Application.Manager;

import Application.Database.DatabaseManager;
import Application.Entities.Base.Employee;
import Application.Entities.DTO.EmployeeAuthenticationDTO;
import Application.Manager.Interface.IEmployeeManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
  @Override public void addEmployee(EmployeeAuthenticationDTO employee)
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

  @Override public List<Employee> getAllEmployees(Optional<String> nameFilter, Optional<String> positionFilter)
  {
    return applyFilters(dbs.getEmployeeDAO().getAllEmployees(), nameFilter, positionFilter);
  }

  /**
   * The implementation for deleting an {@link Employee}
   * @param id The ID of the {@link Employee} to be deleted
   */
  @Override public void deleteEmployee(int id)
  {
    dbs.getEmployeeDAO().deleteEmployee(id);
  }

  /**
   * The implementation for editing an {@link Employee}
   * @param id The ID of the {@link Employee} to be edited
   * @param employee The entity containing the edited information
   * @return The edited {@link Employee}
   */
  @Override public Employee editEmployee(int id, Employee employee)
  {
    return dbs.getEmployeeDAO().editEmployee(id, employee);
  }

  /**
   * Method for applying filters to a list of {@link Employee} entities
   * @param allEmployees The list of {@link Employee} entities
   * @param nameFilter The filter to be applied to each entity's name
   * @param positionFilter The filter to be applied to each entity's position
   * @return The filtered list of {@link Employee} entities
   */
  private List<Employee> applyFilters(List<Employee> allEmployees, Optional<String> nameFilter, Optional<String> positionFilter)
  {
    List<Employee> filteredEmployees = new ArrayList<>(allEmployees);
    if(nameFilter.isPresent())
    {
      filteredEmployees = filteredEmployees.stream().filter(employee -> employee.getName().toLowerCase().contains(
          nameFilter.get().toLowerCase())).toList();
    }
    if (positionFilter.isPresent())
    {
      filteredEmployees = filteredEmployees.stream().filter(employee -> employee.getPosition().toLowerCase().contains(
          positionFilter.get().toLowerCase())).toList();
    }

    return filteredEmployees;
  }
}
