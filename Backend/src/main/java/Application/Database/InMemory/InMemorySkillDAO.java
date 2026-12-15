package Application.Database.InMemory;

import Application.Database.Interface.ISkillDAO;
import Application.Entities.Base.Role;
import Application.Entities.Base.Skill;
import Application.Entities.DTO.EmployeeSkillAndTraining;

import java.util.ArrayList;
import java.util.List;
import Application.Entities.Base.Employee;

public class InMemorySkillDAO implements ISkillDAO
{
  private List<EmployeeSkillAndTraining> employees = new ArrayList<>();
  public static InMemorySkillDAO instance;
  private InMemorySkillDAO()
  {
    employees.add(new EmployeeSkillAndTraining(new Employee(0, "janedoe@gmail.com", "Jane Doe", "Receptionist", 30.5f, Role.EMPLOYEE), new ArrayList<>(), new ArrayList<>()));
    employees.add(new EmployeeSkillAndTraining(new Employee(1, "johndoe@gmail.com", "John Doe", "Engineer", 40.5f, Role.EMPLOYEE), new ArrayList<>(), new ArrayList<>()));
    employees.add(new EmployeeSkillAndTraining(new Employee(2, "marysue@gmail.com", "Mary Sue", "Manager", 100f, Role.MANAGER), new ArrayList<>(), new ArrayList<>()));
  }

  public void resetDatabase()
  {
    employees = new ArrayList<>();

    employees.add(new EmployeeSkillAndTraining(new Employee(0, "janedoe@gmail.com", "Jane Doe", "Receptionist", 30.5f, Role.EMPLOYEE), new ArrayList<>(), new ArrayList<>()));
    employees.add(new EmployeeSkillAndTraining(new Employee(1, "johndoe@gmail.com", "John Doe", "Engineer", 40.5f, Role.EMPLOYEE), new ArrayList<>(), new ArrayList<>()));
    employees.add(new EmployeeSkillAndTraining(new Employee(2, "marysue@gmail.com", "Mary Sue", "Manager", 100f, Role.MANAGER), new ArrayList<>(), new ArrayList<>()));
  }

  public synchronized static InMemorySkillDAO getInstance()
  {
    if(instance == null)
    {
      instance = new InMemorySkillDAO();
    }
    return instance;
  }

  /**
   * The in memory implementation of adding a {@link Skill} to an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skill The {@link Skill} to be added to {@link Employee}
   */
  @Override
  public void addSkillToEmployee(int employeeId, Skill skill)
  {
    EmployeeSkillAndTraining employee = employees.stream()
            .filter(entry -> entry.getEmployee().getId() == employeeId)
            .findFirst()
            .orElse(null);

    if (employee == null)
    {
      employee = new EmployeeSkillAndTraining(
              InMemoryEmployeeDAO.getInstance().getEmployee(employeeId),
              new ArrayList<>(),
              new ArrayList<>()
      );
      employees.add(employee);
    }

    List<Skill> skills = new ArrayList<>(employee.getSkills());

    skill.setId(skills.stream()
            .mapToInt(Skill::getId)
            .max()
            .orElse(0) + 1);

    skills.add(skill);
    employee.setSkills(skills);
  }

  /**
   * In memory implementation of retrieving a {@link Skill} for an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skillId The ID of the {@link Skill}
   * @return The {@link Skill} of the {@link Employee}
   */
  @Override public Skill getSkillForEmployee(int employeeId, int skillId)
  {
    return employees.stream().filter(employee -> employee.getEmployee().getId() == employeeId)
        .findFirst().orElseThrow()
        .getSkills().stream().filter(skill -> skill.getId() == skillId)
        .findFirst().orElseThrow();
  }

  /**
   * In memory implementation of retrieving all {@link Skill} entities for an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @return The {@link List} of {@link Skill} entities
   */
  @Override public List<Skill> getAllSkillsForEmployee(int employeeId)
  {
    EmployeeSkillAndTraining temp = employees.stream().filter(employee -> employee.getEmployee().getId() == employeeId)
        .findFirst().orElse(null);
    return temp != null ? temp.getSkills() : List.of();

  }

  /**
   * In memory implementation of editing a {@link Skill} belonging to an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skillId The ID of the {@link Skill}
   * @param skill The {@link Skill} containing updated information
   * @return The edited {@link Skill}
   */
  @Override public Skill editSkillForEmployee(int employeeId, int skillId,
      Skill skill)
  {
    List<Skill> skills = employees.stream().filter(employee -> employee.getEmployee().getId() == employeeId)
        .findFirst().orElseThrow()
        .getSkills();

    for (int i = 0; i < skills.size(); i++)
    {
      if(skills.get(i).getId() == skillId)
      {
        skills.set(i, skill);
      }
    }

    return getSkillForEmployee(employeeId, skillId);
  }

  /**
   * In memory implementation of deleting a {@link Skill} for an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   * @param skillId The ID of the {@link Skill}
   */
  @Override public void deleteSkillForEmployee(int employeeId, int skillId)
  {
    List<Skill> skills = employees.stream().filter(employee -> employee.getEmployee().getId() == employeeId)
        .findFirst().orElseThrow()
        .getSkills();

    for (int i = 0; i < skills.size(); i++)
    {
      if(skills.get(i).getId() == skillId)
      {
        skills.remove(i);
      }
    }
  }

  /**
   * In memory implementation for deleting all relating {@link Skill} of an {@link Employee}
   * @param employeeId The ID of the {@link Employee}
   */
  @Override public void deleteAllSkillsForEmployee(int employeeId)
  {
    employees.stream().filter(employee -> employee.getEmployee().getId() == employeeId)
        .findFirst().orElseThrow()
        .setSkills(List.of());
  }
}
