package Application.Manager.Interface;

import Application.Entities.Base.Employee;
import Application.Entities.DTO.EmployeeAuthenticationDTO;
import Application.Exception.NullSavedToDatabaseException;

import java.util.List;
import java.util.Optional;

public interface IEmployeeManager
{
  /**
   * Interface method for adding an {@link Employee}
   * @param employee The {@link Employee} to be added
   * @throws NullSavedToDatabaseException thrown if a null entity is attempted to be saved
   */
  void addEmployee(EmployeeAuthenticationDTO employee) throws NullSavedToDatabaseException;
  /**
   * Interface method for retrieving an {@link Employee}
   * @param id The ID of the {@link Employee} to be retrieved
   * @return The {@link Employee} retrieved
   */
  Employee getEmployee(int id);
  /**
   * Interface method for retrieving a {@link List} of all {@link Employee} entities
   * @param nameFilter The {@link Optional} filter for the name of the {@link Employee}
   * @param positionFilter The {@link Optional} filter for the position of the {@link Employee}
   * @return The {@link List} of {@link Employee} entities retrieved and filtered
   */
  List<Employee> getAllEmployees(Optional<String> nameFilter, Optional<String> positionFilter);
  /**
   * Interface method for deleting an {@link Employee}
   * @param id The ID of the {@link Employee} to be deleted
   */
  void deleteEmployee(int id);
  /**
   * Interface method for editing an {@link Employee}
   * @param id The ID of the {@link Employee} to be edited
   * @param employee The entity containing the edited information
   * @return The edited {@link Employee}
   */
  Employee editEmployee(int id, Employee employee);
}
