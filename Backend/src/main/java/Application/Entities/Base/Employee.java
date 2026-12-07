package Application.Entities.Base;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class Employee
{
  private int id;
  private String name;
  private String position;
  private float salary;
  private Role role;

  public Employee(Employee copy)
  {
    id = copy.getId();
    name = copy.getName();
    position = copy.getPosition();
    salary = copy.getSalary();
    role = copy.getRole();
  }
}
