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
  @Override public void addEmployeeToProject(Allocation allocation)
  {
    if(allocation.getAllocationPercentage() + getAllocationPercentageForEmployeeForCurrentWeek(allocation.getEmployeeId()) > 100)
    {
      throw new AllocationExceedsHundredPercentException("");
    }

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

  @Override public Allocation editAllocationForEmployee(int employeeId,
      int projectId, Allocation allocation)
  {
    return dbs.getAllocationDAO().editAllocationForEmployee(employeeId, projectId, allocation);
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
}
