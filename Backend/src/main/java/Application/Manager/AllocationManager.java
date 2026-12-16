package Application.Manager;

import Application.Database.DatabaseManager;
import Application.Entities.Base.Allocation;
import Application.Exception.AllocationExceedsHundredPercentException;
import Application.Manager.Interface.IAllocationManager;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public class AllocationManager implements IAllocationManager
{
  private final DatabaseManager dbs;

  public AllocationManager(DatabaseManager dbs)
  {
    this.dbs = dbs;
  }

  /**
   * Implementation for adding an {@link Application.Entities.Base.Employee} to a {@link Application.Entities.Base.Project}
   * The {@link Allocation} is validated before adding
   * @param allocation The {@link Allocation} containing the information
   */
  @Override
  public void addEmployeeToProject(Allocation allocation)
  {
    validateAllocation(allocation, null);

    dbs.getAllocationDAO().addEmployeeToProject(allocation);
  }

  /**
   * Implemented method for getting the {@link Allocation} for an {@link Application.Entities.Base.Employee} for a {@link Application.Entities.Base.Project}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param projectId The ID of the {@link Application.Entities.Base.Project}
   * @return The {@link Allocation} retrieved
   */
  @Override public Allocation getAllocationForProjectAndEmployee(int employeeId,
      int projectId)
  {
    return dbs.getAllocationDAO().getAllocationForProjectAndEmployee(employeeId, projectId);
  }

  /**
   * Implemented method for retrieving all {@link Allocation} for an {@link Application.Entities.Base.Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @return The {@link List} of {@link Allocation} entities
   */
  @Override public List<Allocation> getAllAllocationForEmployee(int employeeId)
  {
    return dbs.getAllocationDAO().getAllAllocationForEmployee(employeeId);
  }

  /**
   * Implemented method for editing an {@link Allocation} belonging to an {@link Application.Entities.Base.Employee}
   * {@link Allocation} gets validated before saving occurs
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param projectId The ID of the {@link Application.Entities.Base.Project}
   * @param allocation The {@link Allocation} containing the updated information
   * @return The edited {@link Allocation}
   */
  @Override
  public Allocation editAllocationForEmployee(
      int employeeId, int projectId, Allocation allocation)
  {
    if (allocation == null)
    {
      throw new IllegalArgumentException(
          "Allocation cannot be null");
    }

    if (allocation.getEmployeeId() != employeeId ||
        allocation.getProjectId() != projectId)
    {
      throw new IllegalArgumentException(
          "Employee ID and project ID cannot be changed");
    }

    validateAllocation(allocation, projectId);

    return dbs.getAllocationDAO().editAllocationForEmployee(
        employeeId, projectId, allocation);
  }

  /**
   * Implementation for deleting an {@link Allocation} from an {@link Application.Entities.Base.Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param projectId The ID of the {@link Application.Entities.Base.Project}
   */
  @Override public void deleteAllocationForEmployee(int employeeId,
      int projectId)
  {
    dbs.getAllocationDAO().deleteAllocationForEmployee(employeeId, projectId);
  }

  /**
   * Implemented method for getting the allocation percentage for an {@link Application.Entities.Base.Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @return The allocation percentage (between 0 and 100)
   */
  @Override
  public int getAllocationPercentageForEmployeeForCurrentWeek(int employeeId)
  {
    LocalDate startOfWeek = LocalDate.now().with(
        TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    LocalDate endOfWeek = startOfWeek.plusDays(6);

    List<Allocation> allocations =
        dbs.getAllocationDAO().getAllAllocationForEmployee(employeeId);

    int highestPercentage = 0;

    LocalDate date = startOfWeek;

    while (!date.isAfter(endOfWeek))
    {
      int dailyPercentage = 0;

      for (Allocation allocation : allocations)
      {
        if (!date.isBefore(allocation.getStartDate()) &&
            !date.isAfter(allocation.getEndDate()))
        {
          dailyPercentage += allocation.getAllocationPercentage();
        }
      }

      highestPercentage = Math.max(
          highestPercentage, dailyPercentage);

      date = date.plusDays(1);
    }

    return highestPercentage;
  }

  /**
   * Method for checking that an allocation can be added into the database
   * @param allocation The {@link Allocation} to be checked
   * @param excludedProjectId Project ID
   */
  private void validateAllocation(
      Allocation allocation, Integer excludedProjectId)
  {
    if (allocation == null)
    {
      throw new IllegalArgumentException(
          "Allocation cannot be null");
    }

    if (allocation.getStartDate() == null ||
        allocation.getEndDate() == null)
    {
      throw new IllegalArgumentException(
          "Allocation dates cannot be null");
    }

    if (allocation.getEndDate().isBefore(
        allocation.getStartDate()))
    {
      throw new IllegalArgumentException(
          "End date cannot be before start date");
    }

    if (allocation.getAllocationPercentage() < 1 ||
        allocation.getAllocationPercentage() > 100)
    {
      throw new IllegalArgumentException(
          "Allocation percentage must be between 1 and 100");
    }

    List<Allocation> existingAllocations =
        dbs.getAllocationDAO().getAllAllocationForEmployee(
            allocation.getEmployeeId());

    LocalDate date = allocation.getStartDate();

    while (!date.isAfter(allocation.getEndDate()))
    {
      int totalPercentage = allocation.getAllocationPercentage();

      for (Allocation existing : existingAllocations)
      {
        if (excludedProjectId != null &&
            existing.getProjectId() == excludedProjectId)
        {
          continue;
        }

        if (!date.isBefore(existing.getStartDate()) &&
            !date.isAfter(existing.getEndDate()))
        {
          totalPercentage +=
              existing.getAllocationPercentage();
        }
      }

      if (totalPercentage > 100)
      {
        throw new AllocationExceedsHundredPercentException(
            "Employee allocation exceeds 100% on " + date);
      }

      date = date.plusDays(1);
    }
  }
}
