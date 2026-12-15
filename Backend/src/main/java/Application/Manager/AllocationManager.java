package Application.Manager;

import Application.Database.DatabaseManager;
import Application.Entities.Base.Allocation;
import Application.Exception.AllocationExceedsHundredPercentException;
import Application.Manager.Interface.IAllocationManager;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

public class AllocationManager implements IAllocationManager
{
  private final DatabaseManager dbs;

  public AllocationManager(DatabaseManager dbs)
  {
    this.dbs = dbs;
  }
  @Override
  public void addEmployeeToProject(Allocation allocation)
  {
    validateAllocation(allocation, null);

    dbs.getAllocationDAO().addEmployeeToProject(allocation);
  }

  @Override public Allocation getAllocationForProjectAndEmployee(int employeeId,
      int projectId)
  {
    return dbs.getAllocationDAO().getAllocationForProjectAndEmployee(employeeId, projectId);
  }

  @Override public List<Allocation> getAllAllocationForEmployee(int employeeId)
  {
    return dbs.getAllocationDAO().getAllAllocationForEmployee(employeeId);
  }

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

  @Override public void deleteAllocationForEmployee(int employeeId,
      int projectId)
  {
    dbs.getAllocationDAO().deleteAllocationForEmployee(employeeId, projectId);
  }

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
