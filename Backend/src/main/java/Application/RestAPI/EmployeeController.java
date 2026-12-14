package Application.RestAPI;

import Application.Entities.Base.Employee;
import Application.Manager.EmployeeManager;
import Application.Manager.Manager;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class EmployeeController
{
  private Manager manager;

  public EmployeeController()
  {
    manager = new Manager();
  }

//  /**
//   * REST API endpoint for adding an {@link Employee} to the database
//   * @param employee The {@link Employee} to be added
//   */
//  @PostMapping("/employees")
//  public void addEmployee(@RequestBody Employee employee)
//  {
//    manager.getEmployeeManager().addEmployee(employee);
//  }

  /**
   * REST API endpoint for retrieving an {@link Employee}
   * @param id The ID of the {@link Employee} to be retrieved
   * @return The retrieved {@link Employee}
   */
  @GetMapping("/employees/{id}")
  public Employee getEmployee(@PathVariable("id") int id)
  {
    return manager.getEmployeeManager().getEmployee(id);
  }

  /**
   * REST API endpoint for getting all {@link Employee} entities
   * @param nameFilter Filter applied for names
   * @param positionFilter Filter applied for position
   * @return The {@link List} of {@link Employee} entities with filters applied
   */
  @GetMapping("/employees")
  public List<Employee> getAllEmployees(
      @RequestParam(name = "nameFilter", required = false) String nameFilter,
      @RequestParam(name = "positionFilter", required = false) String positionFilter
  )
  {
    return manager.getEmployeeManager().getAllEmployees(Optional.ofNullable(nameFilter), Optional.ofNullable(positionFilter));
  }

  /**
   * REST API implementation for deleting an {@link Employee}
   * @param id The ID of the {@link Employee} to be deleted
   */
  @DeleteMapping("/employees/{id}")
  public void deleteEmployee(@PathVariable("id") int id)
  {
    manager.getEmployeeManager().deleteEmployee(id);
  }

  @PutMapping("employees/{id}")
  public Employee editEmployee(@PathVariable("id") int id, @RequestBody Employee employee)
  {
    return manager.getEmployeeManager().editEmployee(id, employee);
  }
}
