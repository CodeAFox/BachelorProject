package Application.RestAPI;

import Application.Entities.Base.Employee;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

public class EmployeeControllerTest
{
  private EmployeeController employeeController;
  private Employee testEmployee;

  @BeforeEach
  public void SetUp()
  {
    employeeController = new EmployeeController();
    testEmployee = new Employee("Jane Doe", "Test position", 30.5f);
  }

  @Test
  public void managerAddEmployeeCanBeCalled()
  {
    Assertions.assertDoesNotThrow(()->
        employeeController.addEmployee(testEmployee));
  }

  @Test
  public void managerGetEmployeeCanBeCalled()
  {
    // Arrange
    employeeController.addEmployee(testEmployee);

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
    employeeController.addEmployee(testEmployee);

    // Assert
    Assertions.assertDoesNotThrow(()->
        employeeController.deleteEmployee(0));
  }

  @Test
  public void editEmployeeCanBeCalled()
  {
    // Arrange
    employeeController.addEmployee(new Employee("test", "temp position", 34));

    // Assert
    Assertions.assertDoesNotThrow(()->
        employeeController.editEmployee(0, testEmployee));
  }
}
