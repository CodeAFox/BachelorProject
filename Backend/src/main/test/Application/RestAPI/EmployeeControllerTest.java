package Application.RestAPI;

import Application.Entities.Base.Employee;
import Application.Entities.Base.Role;
import Application.Entities.DTO.EmployeeAuthenticationDTO;
import Application.Manager.Manager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

public class EmployeeControllerTest
{
  private EmployeeController employeeController;
  private Employee testEmployee;
  private EmployeeAuthenticationDTO testEmployeeDTO;

  private Manager manager;

  @BeforeEach
  public void SetUp()
  {
    manager = new Manager();

    while (!manager.getEmployeeManager().getAllEmployees(Optional.empty(), Optional.empty()).isEmpty())
    {
      manager.getEmployeeManager().deleteEmployee(0);
    }

    employeeController = new EmployeeController();
    testEmployee = new Employee(1, "Jane Doe", "Test position", 30.5f, Role.EMPLOYEE);
    testEmployeeDTO = new EmployeeAuthenticationDTO(testEmployee, "janedoe@gmail.com", "test");
  }

  @Test
  public void managerGetEmployeeCanBeCalled()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployeeDTO);

    // Assert
    Assertions.assertDoesNotThrow(()->
        employeeController.getEmployee(0));
  }

  @Test
  public void getAllEmployeesCanBeCalledWithNoFilters()
  {
    Assertions.assertDoesNotThrow(()->
        employeeController.getAllEmployees(null, null));
  }

  @Test
  public void getAllEmployeesCanBeCalledWithOnlyNameFilter()
  {
    Assertions.assertDoesNotThrow(()->
        employeeController.getAllEmployees("Test", null));
  }

  @Test
  public void getAllEmployeesCanBeCalledWithOnlyPositionFilter()
  {
    Assertions.assertDoesNotThrow(()->
        employeeController.getAllEmployees(null, "manager"));
  }

  @Test
  public void getAllEmployeesCanBeCalledWithAllFilters()
  {
    Assertions.assertDoesNotThrow(()->
        employeeController.getAllEmployees("doe", "manager"));
  }

  @Test
  public void deleteEmployeeCanBeCalled()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(testEmployeeDTO);

    // Assert
    Assertions.assertDoesNotThrow(()->
        employeeController.deleteEmployee(0));
  }

  @Test
  public void editEmployeeCanBeCalled()
  {
    // Arrange
    manager.getEmployeeManager().addEmployee(new EmployeeAuthenticationDTO(new Employee(1, "test", "temp position", 34, Role.EMPLOYEE), "test@gmil.com", "password"));

    // Assert
    Assertions.assertDoesNotThrow(()->
        employeeController.editEmployee(0, testEmployee));
  }
}
