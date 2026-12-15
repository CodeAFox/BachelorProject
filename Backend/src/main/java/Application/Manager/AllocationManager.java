package Application.Manager;

import Application.Database.DatabaseManager;
import Application.Entities.Base.Allocation;
import Application.Exception.AllocationExceedsHundredPercentException;
import Application.Manager.Interface.IAllocationManager;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.Date;
import java.util.List;
import java.util.Locale;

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
    allocation.setEmployeeId(employeeId);
    allocation.setProjectId(projectId);

    validateAllocation(allocation, projectId);

    return dbs.getAllocationDAO()
            .editAllocationForEmployee(employeeId, projectId, allocation);
  }

  @Override public void deleteAllocationForEmployee(int employeeId,
      int projectId)
  {
    dbs.getAllocationDAO().deleteAllocationForEmployee(employeeId, projectId);
  }

  @Override public int getAllocationPercentageForEmployeeForCurrentWeek(int employeeId)
  {
    return getAllocationPercentageForList(
        getProjectsForThisWeek(
            dbs.getAllocationDAO().getAllAllocationForEmployee(employeeId)));
  }

  private List<Allocation> getProjectsForThisWeek(List<Allocation> allocations)
  {
    LocalDate startOfWeek = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    LocalDate endOfWeek = LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

    return allocations.stream().filter(allocation -> allocation.getStartDate().isBefore(startOfWeek)
        && allocation.getEndDate().isAfter(endOfWeek))
        .toList();
  }

  private int getAllocationPercentageForList(List<Allocation> allocations)
  {
    return allocations.stream().map(Allocation::getAllocationPercentage).reduce(0, (percent1, percent2) -> percent1 + percent2);
  }
  private void validateAllocation(
          Allocation proposed, Integer replacedProjectId)
  {
    if (proposed == null
            || proposed.getStartDate() == null
            || proposed.getEndDate() == null
            || proposed.getEndDate().isBefore(proposed.getStartDate())
            || proposed.getAllocationPercentage() < 1
            || proposed.getAllocationPercentage() > 100)
    {
      throw new IllegalArgumentException(
              "Enter valid dates and an allocation percentage from 1 to 100."
      );
    }

    List<Allocation> existing = dbs.getAllocationDAO()
            .getAllAllocationForEmployee(proposed.getEmployeeId())
            .stream()
            .filter(allocation -> replacedProjectId == null
                    || allocation.getProjectId() != replacedProjectId)
            .toList();

    // The total can increase only at the proposed start
    // or when another assignment starts.
    java.util.Set<LocalDate> datesToCheck = new java.util.TreeSet<>();
    datesToCheck.add(proposed.getStartDate());

    for (Allocation allocation : existing)
    {
      LocalDate start = allocation.getStartDate();

      if (!start.isBefore(proposed.getStartDate())
              && !start.isAfter(proposed.getEndDate()))
      {
        datesToCheck.add(start);
      }
    }

    for (LocalDate date : datesToCheck)
    {
      long total = proposed.getAllocationPercentage();

      for (Allocation allocation : existing)
      {
        if (!date.isBefore(allocation.getStartDate())
                && !date.isAfter(allocation.getEndDate()))
        {
          total += allocation.getAllocationPercentage();
        }
      }

      if (total > 100)
      {
        throw new AllocationExceedsHundredPercentException(
                "Allocation exceeds 100% on " + date
        );
      }
    }
  }
}
