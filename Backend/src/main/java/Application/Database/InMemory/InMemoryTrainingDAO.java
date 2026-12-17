package Application.Database.InMemory;

import Application.Database.Interface.ITrainingDAO;
import Application.Entities.Base.Employee;
import Application.Entities.Base.Role;
import Application.Entities.Base.Skill;
import Application.Entities.Base.Training;
import Application.Entities.DTO.EmployeeSkillAndTraining;

import java.util.ArrayList;
import java.util.List;

public class InMemoryTrainingDAO implements ITrainingDAO
{
  private List<EmployeeSkillAndTraining> employees = new ArrayList<>();
  private static InMemoryTrainingDAO instance;

  private InMemoryTrainingDAO()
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

  public synchronized static InMemoryTrainingDAO getInstance()
  {
    if(instance == null)
    {
      instance = new InMemoryTrainingDAO();
    }
    return instance;
  }

  /**
   * In memory implementation of adding {@link Training} entity to an {@link Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param training The {@link Training} entity
   */
  @Override
  public void addTrainingToEmployee(int employeeId, Training training)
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

    List<Training> trainings = new ArrayList<>(employee.getTraining());

    training.setId(trainings.stream()
            .mapToInt(Training::getId)
            .max()
            .orElse(0) + 1);

    trainings.add(training);
    employee.setTraining(trainings);
  }

  /**
   * In memory implementation of retrieving a {@link Training} for an {@link Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee} entity
   * @param trainingId The ID of the {@link Training} entity
   * @return The {@link Training} retrieved
   */
  @Override public Training getTrainingForEmployee(int employeeId,
      int trainingId)
  {
    return employees.stream().filter(employee -> employee.getEmployee().getId() == employeeId)
        .findFirst().orElseThrow()
        .getTraining().stream().filter(training -> training.getId() == trainingId)
        .findFirst().orElseThrow();
  }

  /**
   * In memory implementation for retrieving all {@link Training} for an {@link Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @return The {@link List} of {@link Training} entities retrieved
   */
  @Override public List<Training> getAllTrainingForEmployee(int employeeId)
  {
    EmployeeSkillAndTraining emp = employees.stream().filter(employee -> employee.getEmployee().getId() == employeeId)
        .findFirst().orElse(null);
    return emp != null ? emp.getTraining() : List.of();
  }

  /**
   * In memory implementation for deleting a {@link Training} for an {@link Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param trainingId The ID of the {@link Training}
   */
  @Override public void deleteTrainingForEmployee(int employeeId, int trainingId)
  {
    List<Training> trainings = employees.stream().filter(employee -> employee.getEmployee().getId() == employeeId)
        .findFirst().orElseThrow()
        .getTraining();

    for (int i = 0; i < trainings.size(); i++)
    {
      if(trainings.get(i).getId() == trainingId)
      {
        trainings.remove(i);
      }
    }
  }

  /**
   * The in memory implementation for deleting all {@link Training} entities for {@link Employee}
   * @param employeeId The ID {@link Application.Entities.Base.Employee}
   */
  @Override public void deleteAllTrainingForEmployee(int employeeId)
  {
    employees.stream().filter(employee -> employee.getEmployee().getId() == employeeId)
        .findFirst().orElseThrow()
        .setTraining(List.of());
  }
}
