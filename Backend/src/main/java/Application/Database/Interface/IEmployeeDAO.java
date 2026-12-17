package Application.Database.Interface;

import Application.Entities.Base.Employee;
import Application.Entities.DTO.EmployeeAuthenticationDTO;
import Application.Exception.NullSavedToDatabaseException;

import java.util.List;

public interface IEmployeeDAO
{
  /**
   * Interface method for saving an employee to the database
   * @param employee The {@link Employee} to be saved
   * @throws NullSavedToDatabaseException thrown if a null entity is attempted to be saved
   */
  void addEmployee(EmployeeAuthenticationDTO employee) throws NullSavedToDatabaseException;
  /**
   * Interface method for getting an {@link Employee} from the database
   * @param id The ID of the {@link Employee} to be retrieved
   * @return The {@link Employee} retrieved from the database
   */
  Employee getEmployee(int id);
  /**
   * Interface method for getting a {@link List<Employee>} of all employees
   * @return The {@link List} of {@link Employee} entities
   */
  List<Employee> getAllEmployees();
  /**
   * Interface method for deleting a {@link Employee}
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
  EmployeeAuthenticationDTO getEmployeeByEmail(String email);
}
