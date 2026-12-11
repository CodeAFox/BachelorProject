package Application.Entities.DTO;

import Application.Entities.Base.Employee;
import Application.Entities.Base.Skill;
import Application.Entities.Base.Training;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class EmployeeSkillAndTraining
{
  private Employee employee;
  private List<Skill> skills;
  private List<Training> training;
}
