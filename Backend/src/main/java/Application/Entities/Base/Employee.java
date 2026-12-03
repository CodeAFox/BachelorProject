package Application.Entities.Base;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class Employee
{
  private String name;
  private String position;
  private float salary;

  public Employee(Employee copy)
  {
    name = copy.getName();
    position = copy.getPosition();
    salary = copy.getSalary();
  }
}
