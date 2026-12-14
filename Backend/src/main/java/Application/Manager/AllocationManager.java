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
  @Override public void addEmployeeToProject(Allocation allocation)
  {
    LocalDate beginning = allocation.getStartDate();

    while (beginning.isBefore(allocation.getEndDate().plusDays(1)))
    {
      if(allocation.getAllocationPercentage() +
          getAllocationPercentageForList(getProjectsForWeek(
              dbs.getAllocationDAO().getAllAllocationForEmployee(allocation.getEmployeeId()), Optional.of(beginning))) > 100)
      {
        throw new AllocationExceedsHundredPercentException("");
      }
      beginning = beginning.plusDays(1);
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
        getProjectsForWeek(
            dbs.getAllocationDAO().getAllAllocationForEmployee(employeeId), Optional.empty()));
  }

  private List<Allocation> getProjectsForWeek(List<Allocation> allocations, Optional<LocalDate> weekIndicator)
  {
    LocalDate startOfWeek = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    LocalDate endOfWeek = LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

    if(weekIndicator.isPresent())
    {
      startOfWeek = weekIndicator.get().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
      endOfWeek = weekIndicator.get().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
    }

    LocalDate finalStartOfWeek = startOfWeek;
    LocalDate finalEndOfWeek = endOfWeek;

    return allocations.stream().filter(allocation -> allocation.getStartDate().isBefore(
            finalStartOfWeek)
            && allocation.getEndDate().isAfter(finalEndOfWeek))
        .toList();
  }

  private int getAllocationPercentageForList(List<Allocation> allocations)
  {
    return allocations.stream().map(Allocation::getAllocationPercentage).reduce(0, (percent1, percent2) -> percent1 + percent2);
  }
}
