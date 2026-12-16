package Application.Database.Interface;

import Application.Entities.Base.Training;

import java.util.List;

public interface ITrainingDAO
{
  /**
   * Interface method for adding {@link Training} to an {@link Application.Entities.Base.Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param training The {@link Training} entity
   */
  void addTrainingToEmployee(int employeeId, Training training);
  /**
   * Interface method for retrieving all {@link Training} for an {@link Application.Entities.Base.Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee} entity
   * @param trainingId The ID of the {@link Training} entity
   * @return The {@link Training} entity
   */
  Training getTrainingForEmployee(int employeeId, int trainingId);
  /**
   * Interface method for getting all {@link Training} for an {@link Application.Entities.Base.Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @return The {@link List} of {@link Training} entities for {@link Application.Entities.Base.Employee}
   */
  List<Training> getAllTrainingForEmployee(int employeeId);
  /**
   * Interface method for deleting {@link Training} for {@link Application.Entities.Base.Employee}
   * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
   * @param trainingId The ID of the {@link Training}
   */
  void deleteTrainingForEmployee(int employeeId, int trainingId);
  /**
   * Interface method for deleting all {@link Training} entities for {@link Application.Entities.Base.Employee}
   * @param employeeId The ID {@link Application.Entities.Base.Employee}
   */
  void deleteAllTrainingForEmployee(int employeeId);
}
