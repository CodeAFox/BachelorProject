package Application.RestAPI;

import Application.Entities.Base.Employee;
import Application.Entities.Base.Skill;
import Application.Entities.Base.Training;
import Application.Entities.DTO.EmployeeSkillAndTraining;
import Application.Manager.Manager;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class EmployeeController
{
  private final Manager manager;

  public EmployeeController()
  {
    manager = new Manager();
  }

  /**
   * REST API endpoint for retrieving an {@link EmployeeSkillAndTraining}
   * @param id The ID of the {@link Employee} to be retrieved
   * @return The retrieved {@link EmployeeSkillAndTraining}
   */
  @GetMapping("/employees/{id}")
  public EmployeeSkillAndTraining getEmployee(@PathVariable int id)
  {
    return manager.getEmployeeManager().getEmployee(id);
  }

  /**
   * REST API endpoint for getting all {@link EmployeeSkillAndTraining} entities
   * @param nameFilter Filter applied for names
   * @param positionFilter Filter applied for position
   * @return The {@link List} of {@link EmployeeSkillAndTraining} entities with filters applied
   */
  @GetMapping("/employees")
  public List<EmployeeSkillAndTraining> getAllEmployees(
      @RequestParam(name = "nameFilter", required = false)
      String nameFilter,
      @RequestParam(name = "positionFilter", required = false)
      String positionFilter
  )
  {
    return manager.getEmployeeManager().getAllEmployees(
        Optional.ofNullable(nameFilter),
        Optional.ofNullable(positionFilter)
    );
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

  /**
   * REST API endpoint for editing an {@link Employee}
   * @param id The ID of the {@link Employee}
   * @param employee The {@link Employee} entity containing the updated information
   * @return The edited {@link Employee}
   */
  @PutMapping("employees/{id}")
  public Employee editEmployee(@PathVariable int id, @RequestBody Employee employee)
  {
    return manager.getEmployeeManager().editEmployee(id, employee);
  }

  /**
   * REST API endpoint for editing a {@link Skill} belonging to an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skillId The ID of the {@link Skill}
   * @param skill The {@link Skill} containing the updated information
   * @return The {@link EmployeeSkillAndTraining} entity containing all updated information
   */
  @PutMapping("employees/{employeeId}/skills/{skillId}")
  public EmployeeSkillAndTraining editSkillForEmployee(@PathVariable int employeeId, @PathVariable int skillId, @RequestBody
  Skill skill)
  {
    return manager.getEmployeeManager().editSkillForEmployee(employeeId, skillId, skill);
  }

  /**
   * REST API endpoint for deleting an {@link Skill} from an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skillId The ID of the {@link Skill}
   */
  @DeleteMapping("employees/{employeeId}/skills/{skillId}")
  public void deleteSkillForEmployee(@PathVariable int employeeId, @PathVariable int skillId)
  {
    manager.getEmployeeManager().deleteSkillForEmployee(employeeId, skillId);
  }

  /**
   * REST API endpoint for deleting a {@link Training} from an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param trainingId The ID of the {@link Training}
   */
  @DeleteMapping("employees/{employeeId}/training/{trainingId}")
  public void deleteTrainingForEmployee(@PathVariable int employeeId, @PathVariable int trainingId)
  {
    manager.getEmployeeManager().deleteTrainingForEmployee(employeeId, trainingId);
  }

  /**
   * REST API endpoint for adding a {@link Skill} to an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skill The {@link Skill} to be added
   */
  @PostMapping("employee/{employeeId}/skills")
  public void addSkillToEmployee(@PathVariable int employeeId, @RequestBody Skill skill)
  {
    manager.getEmployeeManager().addSkillForEmployee(employeeId, skill);
  }

  /**
   * REST API endpoint for adding a {@link Training} to an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param training The {@link Training} to be added
   */
  @PostMapping("employee/{employeeId}/training")
  public void addTrainingToEmployee(@PathVariable int employeeId, @RequestBody
  Training training)
  {
    manager.getEmployeeManager().addTrainingForEmployee(employeeId, training);
  }
}
