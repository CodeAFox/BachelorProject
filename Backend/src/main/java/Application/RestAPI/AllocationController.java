package Application.RestAPI;

import Application.Entities.Base.Allocation;
import Application.Manager.AllocationManager;
import Application.Manager.Manager;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AllocationController
{
  private Manager manager;

  public AllocationController()
  {
    manager = new Manager();
  }

  @PostMapping("/allocations")
  public void allocateEmployeeToProject(@RequestBody Allocation allocation)
  {
    manager.getAllocationManager().addEmployeeToProject(allocation);
  }

  @GetMapping("/projects/{projectId}/employees/{employeeId}")
  public Allocation getAllocationForEmployeeForProject(@PathVariable("projectId") int projectId, @PathVariable("employeeId") int employeeId)
  {
    return manager.getAllocationManager().getAllocationForProjectAndEmployee(employeeId, projectId);
  }

  @GetMapping("/projects/employees/{employeeId}")
  public List<Allocation> getAllocationsForEmployee(@PathVariable("employeeId") int employeeId)
  {
    return manager.getAllocationManager().getAllAllocationForEmployee(employeeId);
  }

  @PutMapping("/projects/{projectId}/employees/{employeeId}")
  public Allocation editAllocationForEmployee(@PathVariable("projectId") int projectId, @PathVariable("employeeId") int employeeId, @RequestBody Allocation allocation)
  {
    return manager.getAllocationManager().editAllocationForEmployee(employeeId, projectId, allocation);
  }

  @DeleteMapping("/projects/{projectId}/employees/{employeeId}")
  public void deleteEmployeeFromProject(
          @PathVariable("projectId") int projectId,
          @PathVariable("employeeId") int employeeId)
  {
    manager.getAllocationManager()
            .deleteAllocationForEmployee(employeeId, projectId);
  }

  @GetMapping("/employees/{employeeId}/allocationPercentage")
  public int getAllocationForWeekForEmployee(@PathVariable("employeeId")  int employeeId)
  {
    return manager.getAllocationManager().getAllocationPercentageForEmployeeForCurrentWeek(employeeId);
  }

}
