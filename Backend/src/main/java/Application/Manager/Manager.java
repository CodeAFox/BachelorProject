package Application.Manager;

import Application.Database.DatabaseManager;
import Application.Manager.Interface.IEmployeeManager;
import Application.Manager.Interface.IProjectManager;
import Application.Security.Configuration.SecurityConfig;
import lombok.AccessLevel;
import lombok.Getter;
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
  private final AuthUserDetailsManager authUserDetailsManager;
  @Getter(AccessLevel.NONE)
  private final DatabaseManager dbs;
  private final SecurityConfig config;

  /**
   * Constructor.
   * Creates the database instance that is then passed on to the managers.
   */
  public Manager()
  {
    dbs = new DatabaseManager();
    config = new SecurityConfig();

    projectManager = new ProjectManager(dbs);
    employeeManager = new EmployeeManager(dbs);
    authUserDetailsManager = new AuthUserDetailsManager(dbs, config.passwordEncoder());
  }
}
