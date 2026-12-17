package Application.Database.InMemory;

import Application.Database.Interface.IEmployeeDAO;
import Application.Entities.Base.Employee;
import Application.Entities.Base.Role;
import Application.Entities.DTO.EmployeeAuthenticationDTO;
import Application.Exception.NullSavedToDatabaseException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.ArrayList;
import java.util.List;

public class InMemoryEmployeeDAO implements IEmployeeDAO
{
  private ArrayList<EmployeeAuthenticationDTO> employees = new ArrayList<>();
  private int nextId = 2;
  public static InMemoryEmployeeDAO instance;

  private InMemoryEmployeeDAO()
  {
    employees.add(new EmployeeAuthenticationDTO(new Employee(1, "janedoe@gmail.com", "Jane Doe", "Software Engineer", 30.5f, Role.MANAGER), "janedoe@gmail.com", "$2a$10$doC8diJDjzfT37uz73luSu6C1Fi4/QrI2ER69zwSGGc5O.wgf6FLW"));
  }
  public static synchronized InMemoryEmployeeDAO getInstance()
  {
    if(instance == null)
    {
      instance = new InMemoryEmployeeDAO();
    }
    return instance;
  }

  public void resetDatabase()
  {
    employees = new ArrayList<>();
  }

  /**
   * In memory implementation of add employee. Adds an {@link Employee} to the {@link ArrayList}
   * @param employee The {@link Employee} to be saved
   * @throws NullSavedToDatabaseException thrown if a null entity is attempted to be saved to the database
   */
  @Override public void addEmployee(EmployeeAuthenticationDTO employee)
      throws NullSavedToDatabaseException
  {
    if(employee == null)
    {
      throw new NullSavedToDatabaseException("Employee");
    }
    if (employee.getEmployee() == null)
    {
      throw new NullSavedToDatabaseException("Employee");
    }

    employee.getEmployee().setId(nextId++);
    employees.add(employee);
  }

  /**
   * In memory implementation of retrieving an employee
   * @param id The ID of the {@link Employee} to be retrieved from the {@link ArrayList}
   * @return The {@link Employee} retrieved from the {@link ArrayList}
   */
  public Employee getEmployee(int id)
  {
    return employees.get(findEmployeeIndex(id)).getEmployee();
  }

  /**
   * The in memory implementation of retrieving all {@link Employee} entities
   * @return The {@link List} of {@link Employee} entities
   */
  @Override public List<Employee> getAllEmployees()
  {
    return new ArrayList<>(employees.stream().map(
        EmployeeAuthenticationDTO::getEmployee).toList());
  }

  /**
   * The in memory implementation of deleting an {@link Employee}
   * @param id The ID of the {@link Employee} to be deleted
   */
  @Override public void deleteEmployee(int id)
  {
    employees.remove(findEmployeeIndex(id));
  }

  /**
   * The in memory implementation for editing an {@link Employee}
   * @param id The ID of the {@link Employee} to be edited
   * @param employee The entity containing the edited information
   * @return The edited {@link Employee}
   */
  @Override public Employee editEmployee(int id, Employee employee)
  {
    int index = findEmployeeIndex(id);

    EmployeeAuthenticationDTO temp = employees.get(index);
    employee.setId(id);
    temp.setEmployee(employee);
    employees.set(index, temp);

    return temp.getEmployee();
  }

  @Override public EmployeeAuthenticationDTO getEmployeeByEmail(String email)
  {
    return employees.stream().filter(employee -> employee.getEmail().equals(email)).findFirst().orElse(null);
  }
  private int findEmployeeIndex(int id)
  {
    for (int index = 0; index < employees.size(); index++)
    {
      if (employees.get(index).getEmployee().getId() == id)
      {
        return index;
      }
    }

    throw new IllegalArgumentException(
            "Employee with ID " + id + " was not found."
    );
  }
}
