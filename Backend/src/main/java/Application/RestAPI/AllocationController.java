package Application.RestAPI;

import Application.Entities.Base.Allocation;
import Application.Manager.Manager;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AllocationController
{
  private final Manager manager;

  public AllocationController()
  {
    manager = new Manager();
  }

  /**
   * REST API endpoint for allocating an {@link Application.Entities.Base.Employee} to a {@link Application.Entities.Base.Project}
   * @param allocation The {@link Allocation} containing the information
   */
  @PostMapping("/allocations")
  public void allocateEmployeeToProject(@RequestBody Allocation allocation)
  {
    manager.getAllocationManager().addEmployeeToProject(allocation);
  }

  /**
   * REST API endpoint for retrieving an {@link Application.Entities.Base.Employee}'s associated {@link Allocation} to a {@link Application.Entities.Base.Project}
   * @param projectId The ID of the {@link Application.Entities.Base.Project}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @return The {@link Allocation} retrieved
   */
  @GetMapping("/projects/{projectId}/employees/{employeeId}")
  public Allocation getAllocationForEmployeeForProject(@PathVariable int projectId, @PathVariable int employeeId)
  {
    return manager.getAllocationManager().getAllocationForProjectAndEmployee(employeeId, projectId);
  }

  /**
   * REST API endpoint for getting all {@link Allocation}s for an {@link Application.Entities.Base.Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @return The {@link List} of {@link Allocation} entities
   */
  @GetMapping("/projects/employees/{employeeId}")
  public List<Allocation> getAllocationsForEmployee(@PathVariable int employeeId)
  {
    return manager.getAllocationManager().getAllAllocationForEmployee(employeeId);
  }

  /**
   * REST API endpoint for editing an {@link Allocation} for an {@link Application.Entities.Base.Employee}
   * @param projectId The ID of the associated {@link Application.Entities.Base.Project}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param allocation The {@link Allocation} containing updated information
   * @return The updated {@link Allocation}
   */
  @PutMapping("/projects/{projectId}/employees/{employeeId}")
  public Allocation editAllocationForEmployee(@PathVariable int projectId, @PathVariable int employeeId, @RequestBody Allocation allocation)
  {
    return manager.getAllocationManager().editAllocationForEmployee(employeeId, projectId, allocation);
  }

  /**
   * REST API endpoint for deleting an {@link Allocation} from an {@link Application.Entities.Base.Employee}
   * @param projectId The ID of the associated {@link Application.Entities.Base.Project}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   */
  @DeleteMapping("/projects/{projectId}/employees/{employeeId}")
  public void deleteEmployeeFromProject(@PathVariable int projectId, @PathVariable int employeeId)
  {
    manager.getAllocationManager().deleteAllocationForEmployee(employeeId, projectId);
  }

  /**
   * REST API endpoint for retrieving the allocation percentage for an {@link Application.Entities.Base.Employee} for the current week
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @return The allocation percentage (from 0 to 100)
   */
  @GetMapping("/employees/{employeeId}/allocationPercentage")
  public int getAllocationForWeekForEmployee(@PathVariable int employeeId)
  {
    return manager.getAllocationManager().getAllocationPercentageForEmployeeForCurrentWeek(employeeId);
  }

}
