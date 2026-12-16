package Application.Manager.Interface;

import Application.Entities.Base.Employee;
import Application.Entities.Base.Skill;
import Application.Entities.Base.Training;
import Application.Entities.DTO.EmployeeAuthenticationDTO;
import Application.Entities.DTO.EmployeeSkillAndTraining;
import Application.Exception.NullSavedToDatabaseException;

import java.util.List;
import java.util.Optional;

public interface IEmployeeManager
{
  /**
   * Interface method for registering a new {@link EmployeeAuthenticationDTO}
   * @param employee The {@link EmployeeAuthenticationDTO} to be added
   * @throws NullSavedToDatabaseException thrown if a null entity is attempted to be saved
   */
  void addEmployee(EmployeeAuthenticationDTO employee) throws NullSavedToDatabaseException;
  /**
   * Interface method for retrieving an {@link Employee}
   * @param id The ID of the {@link Employee} to be retrieved
   * @return The {@link Employee} retrieved
   */
  EmployeeSkillAndTraining getEmployee(int id);
  /**
   * Interface method for retrieving a {@link List} of all {@link EmployeeSkillAndTraining} entities
   * @param nameFilter The {@link Optional} filter for the name of the {@link Employee}
   * @param positionFilter The {@link Optional} filter for the position of the {@link Employee}
   * @return The {@link List} of {@link EmployeeSkillAndTraining} entities retrieved and filtered
   */
  List<EmployeeSkillAndTraining> getAllEmployees(Optional<String> nameFilter, Optional<String> positionFilter);
  /**
   * Interface method for deleting an {@link Employee}
   * @param id The ID of the {@link Employee} to be deleted
   */
  void deleteEmployee(int id);
  /**
   * Interface method for editing an {@link Employee}
   * @param id The ID of the {@link Employee} to be edited
   * @param employee The entity containing the edited information
   * @return The edited {@link Employee}
   */
  Employee editEmployee(int id, Employee employee);

  /**
   * Method for editing a {@link Skill} of an {@link EmployeeSkillAndTraining} entity
   * @param employeeId The ID of the {@link Employee}
   * @param skillId The ID of the {@link Skill}
   * @param skill The {@link Skill} containing the updated information
   * @return The updated {@link EmployeeSkillAndTraining}
   */
  EmployeeSkillAndTraining editSkillForEmployee(int employeeId, int skillId, Skill skill);
  /**
   * Interface method for deleting a {@link Skill} from an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skillId The ID of the {@link Skill}
   */
  void deleteSkillForEmployee(int employeeId, int skillId);
  /**
   * Interface method for deleting a {@link Application.Entities.Base.Training} from an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param trainingId The ID of the {@link Application.Entities.Base.Training}
   */
  void deleteTrainingForEmployee(int employeeId, int trainingId);

  /**
   * Interface method for adding a {@link Skill} to an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skill The {@link Skill} to be added
   */
  void addSkillForEmployee(int employeeId, Skill skill);
  /**
   * Interface method for adding a {@link Training} to an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param training The {@link Training} to be added
   */
  void addTrainingForEmployee(int employeeId, Training training);
}
