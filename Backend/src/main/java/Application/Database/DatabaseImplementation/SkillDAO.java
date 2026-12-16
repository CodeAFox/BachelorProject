package Application.Database.DatabaseImplementation;

import Application.Database.DatabaseConnection;
import Application.Database.Interface.ISkillDAO;
import Application.Entities.Base.Skill;
import Application.Entities.Base.SkillLevel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SkillDAO implements ISkillDAO
{
    /**
     * Database implementation for adding a {@link Skill} to an {@link Application.Entities.Base.Employee}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
     * @param skill The {@link Skill} to be added to {@link Application.Entities.Base.Employee}
     */
    @Override
    public void addSkillToEmployee(int employeeId, Skill skill)
    {
        if (skill == null)
        {
            throw new IllegalArgumentException("Skill cannot be null");
        }

        String insertSkillSql =
            "INSERT INTO skill (name) VALUES (?) ON CONFLICT (name) DO NOTHING";

        String getSkillSql =
            "SELECT skill_id FROM skill WHERE name = ?";

        String insertEmployeeSkillSql =
            "INSERT INTO employee_skill (employee_id, skill_id, level) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection())
        {
            connection.setAutoCommit(false);

            try
            {
                // Add the skill if it does not already exist
                try (PreparedStatement statement =
                    connection.prepareStatement(insertSkillSql))
                {
                    statement.setString(1, skill.getName());
                    statement.executeUpdate();
                }

                // Retrieve the skill ID
                int skillId;

                try (PreparedStatement statement =
                    connection.prepareStatement(getSkillSql))
                {
                    statement.setString(1, skill.getName());

                    try (ResultSet result = statement.executeQuery())
                    {
                        if (!result.next())
                        {
                            throw new IllegalArgumentException("Skill not found");
                        }

                        skillId = result.getInt("skill_id");
                    }
                }

                // Assign the skill to the employee
                try (PreparedStatement statement =
                    connection.prepareStatement(insertEmployeeSkillSql))
                {
                    statement.setInt(1, employeeId);
                    statement.setInt(2, skillId);
                    statement.setString(3, skill.getLevel().name().toLowerCase());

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
            throw new RuntimeException("Could not add skill to employee", e);
        }
    }

    /**
     * Database implementation of retrieving a {@link Skill} for an {@link Application.Entities.Base.Employee}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
     * @param skillId The ID of the {@link Skill}
     * @return The {@link Skill} retrieved
     */
    @Override
    public Skill getSkillForEmployee(int employeeId, int skillId)
    {
        String sql =
            "SELECT s.skill_id, s.name, es.level " +
                "FROM skill s " +
                "JOIN employee_skill es ON s.skill_id = es.skill_id " +
                "WHERE es.employee_id = ? AND es.skill_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, employeeId);
            statement.setInt(2, skillId);

            try (ResultSet result = statement.executeQuery())
            {
                if (result.next())
                {
                    return new Skill(
                        result.getInt("skill_id"),
                        result.getString("name"),
                        SkillLevel.valueOf(
                            result.getString("level").toUpperCase())
                    );
                }
            }

            throw new IllegalArgumentException("Employee skill not found");
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not get employee skill", e);
        }
    }

    /**
     * Database implementation for retrieving all associated {@link Skill} entities for an {@link Application.Entities.Base.Employee}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
     * @return The {@link List} of {@link Skill} entities
     */
    @Override
    public List<Skill> getAllSkillsForEmployee(int employeeId)
    {
        List<Skill> skills = new ArrayList<>();

        String sql =
            "SELECT s.skill_id, s.name, es.level " +
                "FROM skill s " +
                "JOIN employee_skill es ON s.skill_id = es.skill_id " +
                "WHERE es.employee_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, employeeId);

            try (ResultSet result = statement.executeQuery())
            {
                while (result.next())
                {
                    Skill skill = new Skill(
                        result.getInt("skill_id"),
                        result.getString("name"),
                        SkillLevel.valueOf(
                            result.getString("level").toUpperCase())
                    );

                    skills.add(skill);
                }
            }

            return skills;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not get employee skills", e);
        }
    }

    /**
     * Database implementation for editing a {@link Skill} of an {@link Application.Entities.Base.Employee}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
     * @param skillId The ID of the {@link Skill}
     * @param skill The {@link Skill} containing updated information
     * @return The edited {@link Skill}
     */
    @Override
    public Skill editSkillForEmployee(int employeeId, int skillId, Skill skill)
    {
        if (skill == null)
        {
            throw new IllegalArgumentException("Skill cannot be null");
        }

        Skill existingSkill = getSkillForEmployee(employeeId, skillId);

        if (!existingSkill.getName().equals(skill.getName()))
        {
            throw new IllegalArgumentException("Skill name cannot be changed");
        }

        String sql =
            "UPDATE employee_skill SET level = ? " +
                "WHERE employee_id = ? AND skill_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, skill.getLevel().name().toLowerCase());
            statement.setInt(2, employeeId);
            statement.setInt(3, skillId);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0)
            {
                throw new IllegalArgumentException("Employee skill not found");
            }

            return getSkillForEmployee(employeeId, skillId);
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not edit employee skill", e);
        }
    }

    /**
     * Database implementation for deleting a {@link Skill} of an {@link Application.Entities.Base.Employee}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
     * @param skillId The ID of the {@link Skill}
     */
    @Override
    public void deleteSkillForEmployee(int employeeId, int skillId)
    {
        String sql =
            "DELETE FROM employee_skill " +
                "WHERE employee_id = ? AND skill_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, employeeId);
            statement.setInt(2, skillId);

            int rowsDeleted = statement.executeUpdate();

            if (rowsDeleted == 0)
            {
                throw new IllegalArgumentException("Employee skill not found");
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not delete employee skill", e);
        }
    }

    /**
     * Database implementation of deleting all associated {@link Skill} entities of an {@link Application.Entities.Base.Employee}
     * @param employeeId The ID of the {@link Application.Entities.Base.Employee}
     */
    @Override
    public void deleteAllSkillsForEmployee(int employeeId)
    {
        EmployeeDAO employeeDAO = new EmployeeDAO();

        employeeDAO.getEmployee(employeeId);

        String sql = "DELETE FROM employee_skill WHERE employee_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, employeeId);
            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not delete employee skills", e);
        }
    }
}
