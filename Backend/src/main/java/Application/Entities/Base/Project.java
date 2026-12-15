package Application.Entities.Base;

import lombok.*;

/**
 * Entity for containing projects.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class Project
{
  private int id;
  private String projectName;
  private String description;

  public Project(Project copy)
  {
    id = copy.getId();
    projectName = copy.getProjectName();
    description = copy.getDescription();
  }
}
