package Application.Database.DatabaseImplementation;

import Application.Database.DatabaseConnection;
import Application.Database.Interface.ITrainingDAO;
import Application.Entities.Base.Training;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TrainingDAO implements ITrainingDAO
{
    /**
     * Database implementation of adding {@link Training} to an {@link Application.Entities.Base.Employee}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
     * @param training The {@link Training} entity
     */
    @Override
    public void addTrainingToEmployee(int employeeId, Training training)
    {
        if (training == null)
        {
            throw new IllegalArgumentException("Training cannot be null");
        }

        String insertTrainingSql =
            "INSERT INTO training (name) VALUES (?) ON CONFLICT (name) DO NOTHING";

        String getTrainingSql =
            "SELECT training_id FROM training WHERE name = ?";

        String insertEmployeeTrainingSql =
            "INSERT INTO employee_training (employee_id, training_id) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection())
        {
            connection.setAutoCommit(false);

            try
            {
                // Add the training if it does not already exist
                try (PreparedStatement statement =
                    connection.prepareStatement(insertTrainingSql))
                {
                    statement.setString(1, training.getName());
                    statement.executeUpdate();
                }

                // Retrieve the training ID
                int trainingId;

                try (PreparedStatement statement =
                    connection.prepareStatement(getTrainingSql))
                {
                    statement.setString(1, training.getName());

                    try (ResultSet result = statement.executeQuery())
                    {
                        if (!result.next())
                        {
                            throw new IllegalArgumentException("Training not found");
                        }

                        trainingId = result.getInt("training_id");
                    }
                }

                // Assign the training to the employee
                try (PreparedStatement statement =
                    connection.prepareStatement(insertEmployeeTrainingSql))
                {
                    statement.setInt(1, employeeId);
                    statement.setInt(2, trainingId);

                    statement.executeUpdate();
                }

                connection.commit();
            }
            catch (SQLException | RuntimeException e)
            {
                connection.rollback();
                throw e;
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not add training to employee", e);
        }
    }

    /**
     * Database implementation for retrieving a {@link Training} for an {@link Application.Entities.Base.Employee}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee} entity
     * @param trainingId The ID of the {@link Training} entity
     * @return The {@link Training} retrieved
     */
    @Override
    public Training getTrainingForEmployee(int employeeId, int trainingId)
    {
        String sql =
            "SELECT t.training_id, t.name " +
                "FROM training t " +
                "JOIN employee_training et ON t.training_id = et.training_id " +
                "WHERE et.employee_id = ? AND et.training_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, employeeId);
            statement.setInt(2, trainingId);

            try (ResultSet result = statement.executeQuery())
            {
                if (result.next())
                {
                    return new Training(
                        result.getInt("training_id"),
                        result.getString("name")
                    );
                }
            }

            throw new IllegalArgumentException("Employee training not found");
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not get employee training", e);
        }
    }

    /**
     * Database implementation of retrieving all {@link Training} entities for an {@link Application.Entities.Base.Employee}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
     * @return The {@link List} of {@link Training} entities
     */
    @Override
    public List<Training> getAllTrainingForEmployee(int employeeId)
    {
        List<Training> trainingList = new ArrayList<>();

        String sql =
            "SELECT t.training_id, t.name " +
                "FROM training t " +
                "JOIN employee_training et ON t.training_id = et.training_id " +
                "WHERE et.employee_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, employeeId);

            try (ResultSet result = statement.executeQuery())
            {
                while (result.next())
                {
                    Training training = new Training(
                        result.getInt("training_id"),
                        result.getString("name")
                    );

                    trainingList.add(training);
                }
            }

            return trainingList;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not get employee training list", e);
        }
    }

    /**
     * Database implementation for deleting a {@link Training} from an {@link Application.Entities.Base.Employee}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
     * @param trainingId The ID of the {@link Training}
     */
    @Override
    public void deleteTrainingForEmployee(int employeeId, int trainingId)
    {
        String sql =
            "DELETE FROM employee_training " +
                "WHERE employee_id = ? AND training_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, employeeId);
            statement.setInt(2, trainingId);

            int rowsDeleted = statement.executeUpdate();

            if (rowsDeleted == 0)
            {
                throw new IllegalArgumentException("Employee training not found");
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not delete employee training", e);
        }
    }

    /**
     * Database implementation for deleting all associated {@link Training} from an {@link Application.Entities.Base.Employee}
     * @param employeeId The ID {@link Application.Entities.Base.Employee}
     */
    @Override
    public void deleteAllTrainingForEmployee(int employeeId)
    {
        EmployeeDAO employeeDAO = new EmployeeDAO();

        employeeDAO.getEmployee(employeeId);

        String sql = "DELETE FROM employee_training WHERE employee_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, employeeId);
            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not delete all employee training", e);
        }
    }
}
