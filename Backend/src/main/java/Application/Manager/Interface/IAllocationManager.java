package Application.Manager.Interface;

import Application.Entities.Base.Allocation;

import java.util.Date;
import java.util.List;

public interface IAllocationManager
{

  void addEmployeeToProject(Allocation allocation);
  Allocation getAllocationForProjectAndEmployee(int employeeId, int projectId);
  List<Allocation> getAllAllocationForEmployee(int employeeId);
  Allocation editAllocationForEmployee(int employeeId, int projectId, Allocation allocation);
  void deleteAllocationForEmployee(int employeeId, int projectId);
  int getAllocationPercentageForEmployeeForCurrentWeek(int employeeId);
}
