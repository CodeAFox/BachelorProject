package Application.Database.InMemory;

import Application.Database.Interface.IAllocationDAO;
import Application.Entities.Base.Allocation;

import java.util.ArrayList;
import java.util.List;

public class InMemoryAllocationDAO implements IAllocationDAO
{
  private List<Allocation> allocations = new ArrayList<>();
  private static InMemoryAllocationDAO instance;

  private InMemoryAllocationDAO() {}

  public synchronized static InMemoryAllocationDAO getInstance()
  {
    if(instance == null)
    {
      instance = new InMemoryAllocationDAO();
    }
    return instance;
  }


  @Override public void addEmployeeToProject(Allocation allocation)
  {
    allocations.add(allocation);
  }

  @Override public Allocation getAllocationForProjectAndEmployee(int employeeId,
      int projectId)
  {
    return allocations.stream().filter(allocation ->
        allocation.getEmployeeId() == employeeId &&
            allocation.getProjectId() == projectId)
        .findFirst().orElse(null);
  }

  @Override public List<Allocation> getAllAllocationForEmployee(int employeeId)
  {
    return allocations.stream().filter(allocation ->
            allocation.getEmployeeId() == employeeId)
        .toList();
  }

  @Override public Allocation editAllocationForEmployee(int employeeId,
      int projectId, Allocation allocation)
  {
    for (int i = 0; i < allocations.size(); i++)
    {
      if(allocations.get(i).getEmployeeId() == employeeId && allocations.get(i).getProjectId() == projectId)
      {
        allocations.set(i, allocation);
      }
    }
    return getAllocationForProjectAndEmployee(employeeId, projectId);
  }

  @Override public void deleteAllocationForEmployee(int employeeId,
      int projectId)
  {
    for (int i = 0; i < allocations.size(); i++)
    {
      if(allocations.get(i).getEmployeeId() == employeeId && allocations.get(i).getProjectId() == projectId)
      {
        allocations.remove(i);
      }
    }
  }
  @Override
  public void deleteAllAllocationsForProject(int projectId)
  {
    allocations.removeIf(
            allocation -> allocation.getProjectId() == projectId
    );
  }
}
