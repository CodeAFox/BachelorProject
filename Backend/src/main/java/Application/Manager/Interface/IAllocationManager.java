package Application.Manager.Interface;

import Application.Entities.Base.Allocation;

import java.util.List;

public interface IAllocationManager
{

  /**
   * Interface method for adding an {@link Application.Entities.Base.Employee} to a {@link Application.Entities.Base.Project}
   * @param allocation The {@link Allocation} containing the information
   */
  void addEmployeeToProject(Allocation allocation);
  /**
   * Interface method for retrieving an {@link Allocation} belonging to an {@link Application.Entities.Base.Employee} for a {@link Application.Entities.Base.Project}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param projectId The ID of the {@link Application.Entities.Base.Project}
   * @return The retrieved {@link Allocation}
   */
  Allocation getAllocationForProjectAndEmployee(int employeeId, int projectId);
  /**
   * Interface method for retrieving all {@link Allocation} for an {@link Application.Entities.Base.Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @return The {@link List} of {@link Allocation} entities
   */
  List<Allocation> getAllAllocationForEmployee(int employeeId);
  /**
   * Interface method for editing an {@link Allocation} of an {@link Application.Entities.Base.Employee} for a {@link Application.Entities.Base.Project}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param projectId The ID of the {@link Application.Entities.Base.Project}
   * @param allocation The {@link Allocation} containing the updated information
   * @return The edited {@link Allocation}
   */
  Allocation editAllocationForEmployee(int employeeId, int projectId, Allocation allocation);
  /**
   * Interface method for deleting an {@link Allocation} for an {@link Application.Entities.Base.Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param projectId The ID of the {@link Application.Entities.Base.Project}
   */
  void deleteAllocationForEmployee(int employeeId, int projectId);
  /**
   * Interface method for getting the allocation percentage for an {@link Application.Entities.Base.Employee} for current week
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @return The allocation percentage (between 100 and 0)
   */
  int getAllocationPercentageForEmployeeForCurrentWeek(int employeeId);
}
