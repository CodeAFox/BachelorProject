package Application.Database.Interface;

import Application.Entities.Base.Skill;
import Application.Entities.Base.Employee;

import java.util.List;

public interface ISkillDAO
{
  /**
   * Interface method for adding a skill to an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skill The {@link Skill} to be added to {@link Employee}
   */
  void addSkillToEmployee(int employeeId, Skill skill);
  /**
   * Interface method for getting a {@link Skill} for an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skillId The ID of the {@link Skill}
   * @return The {@link Skill} of the employee
   */
  Skill getSkillForEmployee(int employeeId, int skillId);
  /**
   * Interface method for getting all {@link Skill} entities for an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @return The {@link List} of {@link Skill} entities belonging to the {@link Employee}
   */
  List<Skill> getAllSkillsForEmployee(int employeeId);
  /**
   * Interface method for editing a {@link Skill} belonging to an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skillId The ID of the {@link Skill}
   * @param skill The {@link Skill} containing updated information
   * @return The edited {@link Skill}
   */
  Skill editSkillForEmployee(int employeeId, int skillId, Skill skill);
  /**
   * Interface method for deleting a {@link Skill} from an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skillId The ID of the {@link Skill}
   */
  void deleteSkillForEmployee(int employeeId, int skillId);
  /**
   * Interface method for deleting all {@link Skill} for an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   */
  void deleteAllSkillsForEmployee(int employeeId);
}
