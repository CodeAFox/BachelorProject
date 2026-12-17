package Application.Database.Interface;

import Application.Entities.Base.Allocation;

import java.util.List;

public interface IAllocationDAO
{
  /**
   * Interface method for adding an {@link Application.Entities.Base.Employee} to a {@link Application.Entities.Base.Project}
   * @param allocation The entity containing details relating to {@link Allocation}
   */
  void addEmployeeToProject(Allocation allocation);
  /**
   * Interface method for retrieving all allocations associated with an employee
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param projectId The ID of the {@link Application.Entities.Base.Project}
   * @return The {@link Allocation} for the {@link Application.Entities.Base.Employee} and {@link Application.Entities.Base.Project}
   */
  Allocation getAllocationForProjectAndEmployee(int employeeId, int projectId);
  /**
   * Interface method for retrieving all {@link Allocation} for {@link Application.Entities.Base.Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @return The {@link List} of {@link Allocation} of the {@link Application.Entities.Base.Employee}
   */
  List<Allocation> getAllAllocationForEmployee(int employeeId);
  /**
   * Interface method for editing an {@link Allocation} for an {@link Application.Entities.Base.Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param projectId The ID of the {@link Application.Entities.Base.Project}
   * @param allocation The {@link Allocation} with the updated information
   * @return The edited {@link Allocation}
   */
  Allocation editAllocationForEmployee(int employeeId, int projectId, Allocation allocation);
  /**
   * Interface method for deleting an {@link Allocation} for an {@link Application.Entities.Base.Employee} from a {@link Application.Entities.Base.Project}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param projectId The ID of the {@link Application.Entities.Base.Project}
   */
  void deleteAllocationForEmployee(int employeeId, int projectId);
  void deleteAllAllocationsForProject(int projectId);
}
