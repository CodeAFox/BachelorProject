package Application.Manager;

import Application.Database.DatabaseManager;
import Application.Entities.Base.Employee;
import Application.Entities.Base.Skill;
import Application.Entities.Base.Training;
import Application.Entities.DTO.EmployeeAuthenticationDTO;
import Application.Entities.DTO.EmployeeSkillAndTraining;
import Application.Manager.Interface.IEmployeeManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmployeeManager implements IEmployeeManager
{
  private final DatabaseManager dbs;

  /**
   * Constructor for {@link EmployeeManager}
   * @param dbs The shared {@link DatabaseManager}
   */
  public EmployeeManager(DatabaseManager dbs)
  {
    this.dbs = dbs;
  }

  /**
   * Implementation of adding an {@link EmployeeAuthenticationDTO}
   * @param employee The {@link EmployeeAuthenticationDTO} with credentials to be added
   */
  @Override public void addEmployee(EmployeeAuthenticationDTO employee)
  {
    dbs.getEmployeeDAO().addEmployee(employee);
  }

  /**
   * Implemented method for retrieving a {@link EmployeeSkillAndTraining}
   * @param id The ID of the {@link Employee} to be retrieved
   * @return The {@link EmployeeSkillAndTraining} retrieved
   */
  @Override public EmployeeSkillAndTraining getEmployee(int id)
  {
    EmployeeSkillAndTraining employee = new EmployeeSkillAndTraining();

    employee.setEmployee(dbs.getEmployeeDAO().getEmployee(id));
    employee.setSkills(dbs.getSkillDAO().getAllSkillsForEmployee(id));
    employee.setTraining(dbs.getTrainingDAO().getAllTrainingForEmployee(id));

    return employee;
  }

  /**
   * Implemented method for retrieving all {@link EmployeeSkillAndTraining} from the database
   * @param nameFilter The {@link Optional} filter for the name of the {@link Employee}
   * @param positionFilter The {@link Optional} filter for the position of the {@link Employee}
   * @return The {@link List} of {@link EmployeeSkillAndTraining} entities
   */
  @Override public List<EmployeeSkillAndTraining> getAllEmployees(Optional<String> nameFilter, Optional<String> positionFilter)
  {
    List<EmployeeSkillAndTraining> employees = dbs.getEmployeeDAO().getAllEmployees().stream()
        .map(employee ->
            new EmployeeSkillAndTraining(
                employee,
                dbs.getSkillDAO().getAllSkillsForEmployee(employee.getId()),
                dbs.getTrainingDAO().getAllTrainingForEmployee(employee.getId())
            )).toList();

    return applyFilters(employees, nameFilter, positionFilter);
  }

  /**
   * The implementation for deleting an {@link Employee} and all related {@link Application.Entities.Base.Skill} and {@link Training}
   * @param id The ID of the {@link Employee} to be deleted
   */
  @Override public void deleteEmployee(int id)
  {
    dbs.getSkillDAO().deleteAllSkillsForEmployee(id);
    dbs.getTrainingDAO().deleteAllTrainingForEmployee(id);

    dbs.getEmployeeDAO().deleteEmployee(id);
  }

  /**
   * The implementation for editing an {@link Employee}
   * @param id The ID of the {@link Employee} to be edited
   * @param employee The entity containing the edited information
   * @return The edited {@link Employee}
   */
  @Override public Employee editEmployee(int id, Employee employee)
  {
    return dbs.getEmployeeDAO().editEmployee(id, employee);
  }

  /**
   * Implemented method for editing a {@link Skill} for an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skillId The ID of the {@link Skill}
   * @param skill The {@link Skill} containing the updated information
   * @return The edited {@link EmployeeAuthenticationDTO} entity
   */
  @Override public EmployeeSkillAndTraining editSkillForEmployee(int employeeId,
      int skillId, Skill skill)
  {
    dbs.getSkillDAO().editSkillForEmployee(employeeId, skillId, skill);

    return new EmployeeSkillAndTraining(dbs.getEmployeeDAO().getEmployee(employeeId),
        dbs.getSkillDAO().getAllSkillsForEmployee(employeeId),
        dbs.getTrainingDAO().getAllTrainingForEmployee(employeeId));
  }

  /**
   * Implemented method for deleting a {@link Skill} from an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skillId The ID of the {@link Skill}
   */
  @Override public void deleteSkillForEmployee(int employeeId, int skillId)
  {
    dbs.getSkillDAO().deleteSkillForEmployee(employeeId, skillId);
  }

  /**
   * Implemented method for deleting a {@link Training} from an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param trainingId The ID of the {@link Application.Entities.Base.Training}
   */
  @Override public void deleteTrainingForEmployee(int employeeId,
      int trainingId)
  {
    dbs.getTrainingDAO().deleteTrainingForEmployee(employeeId, trainingId);
  }

  /**
   * Implemented method for adding a {@link Skill} to an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skill The {@link Skill} to be added
   */
  @Override public void addSkillForEmployee(int employeeId, Skill skill)
  {
    dbs.getSkillDAO().addSkillToEmployee(employeeId, skill);
  }

  /**
   * Implemented method for adding a {@link Training} to an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param training The {@link Training} to be added
   */
  @Override public void addTrainingForEmployee(int employeeId,
      Training training)
  {
    dbs.getTrainingDAO().addTrainingToEmployee(employeeId, training);
  }

  /**
   * Method for applying filters to a list of {@link EmployeeSkillAndTraining} entities
   * @param allEmployees The list of {@link EmployeeSkillAndTraining} entities
   * @param nameFilter The filter to be applied to each entity's name
   * @param positionFilter The filter to be applied to each entity's position
   * @return The filtered list of {@link EmployeeSkillAndTraining} entities
   */
  private List<EmployeeSkillAndTraining> applyFilters(List<EmployeeSkillAndTraining> allEmployees, Optional<String> nameFilter, Optional<String> positionFilter)
  {
    List<EmployeeSkillAndTraining> filteredEmployees = new ArrayList<>(allEmployees);
    if(nameFilter.isPresent())
    {
      filteredEmployees = filteredEmployees.stream().filter(employee -> employee.getEmployee().getName().toLowerCase().contains(
          nameFilter.get().toLowerCase())).toList();
    }
    if (positionFilter.isPresent())
    {
      filteredEmployees = filteredEmployees.stream().filter(employee -> employee.getEmployee().getPosition().toLowerCase().contains(
          positionFilter.get().toLowerCase())).toList();
    }

    return filteredEmployees;
  }
}
