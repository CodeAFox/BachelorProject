package Application.RestAPI;

import Application.Entities.Base.Employee;
import Application.Entities.Base.Skill;
import Application.Entities.DTO.EmployeeSkillAndTraining;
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
  public EmployeeSkillAndTraining getEmployee(@PathVariable int id)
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
  public List<EmployeeSkillAndTraining> getAllEmployees(
      @PathVariable(required = false) String nameFilter,
      @PathVariable(required = false) String positionFilter
  )
  {
    return manager.getEmployeeManager().getAllEmployees(Optional.ofNullable(nameFilter), Optional.ofNullable(positionFilter));
  }

  /**
   * REST API implementation for deleting an {@link Employee}
   * @param id The ID of the {@link Employee} to be deleted
   */
  @DeleteMapping("/employees/{id}")
  public void deleteEmployee(@PathVariable int id)
  {
    manager.getEmployeeManager().deleteEmployee(id);
  }

  @PutMapping("employees/{id}")
  public Employee editEmployee(@PathVariable int id, @RequestBody Employee employee)
  {
    return manager.getEmployeeManager().editEmployee(id, employee);
  }

  @PutMapping("employees/{employeeId}/skills/{skillId}")
  public EmployeeSkillAndTraining editSkillForEmployee(@PathVariable int employeeId, @PathVariable int skillId, @RequestBody
      Skill skill)
  {
    return manager.getEmployeeManager().editSkillForEmployee(employeeId, skillId, skill);
  }

}
