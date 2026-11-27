package Application.Entities.Base;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class Employee
{
  private String name;
  private String position;
  private int salary;

  public Employee(Employee copy)
  {
    name = copy.getName();
    position = copy.getPosition();
    salary = copy.getSalary();
  }
}
