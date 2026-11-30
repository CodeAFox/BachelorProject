package Application.RestAPI;

import Application.Entities.Base.Employee;
import Application.Manager.EmployeeManager;
import Application.Manager.Manager;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmployeeController
{
  private Manager manager;

  public EmployeeController()
  {
    manager = new Manager();
  }

  /**
   * REST API endpoint for adding an {@link Employee} to the database
   * @param employee The {@link Employee} to be added
   */
  @PostMapping("/employees")
  public void addEmployee(Employee employee)
  {
    manager.getEmployeeManager().addEmployee(employee);
  }
}
