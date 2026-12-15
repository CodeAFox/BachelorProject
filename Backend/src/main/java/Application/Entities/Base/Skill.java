package Application.Entities.Base;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class Skill
{
  private int id;
  private String name;
  private SkillLevel level;
}
