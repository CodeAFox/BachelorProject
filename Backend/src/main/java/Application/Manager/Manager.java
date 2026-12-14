package Application.Manager;

import Application.Database.DatabaseManager;
import Application.Manager.Interface.IAllocationManager;
import Application.Manager.Interface.IEmployeeManager;
import Application.Manager.Interface.IProjectManager;
import Application.Security.Configuration.SecurityConfig;
import Application.Security.JwtAuthFilter;
import Application.Security.JwtService;
import lombok.AccessLevel;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * The class that contains all the managers for the system.
 * Delegates methods through private manager variables.
 */
@Getter
@Service
public class Manager
{
  private final IProjectManager projectManager;
  private final IEmployeeManager employeeManager;
  private final IAllocationManager allocationManager;
  @Autowired
  private AuthUserDetailsManager authUserDetailsManager;
  @Getter(AccessLevel.NONE)
  private final DatabaseManager dbs;

  /**
   * Constructor.
   * Creates the database instance that is then passed on to the managers.
   */
  public Manager()
  {
    dbs = new DatabaseManager();

    projectManager = new ProjectManager(dbs);
    employeeManager = new EmployeeManager(dbs);
    allocationManager = new AllocationManager(dbs);
  }
}
