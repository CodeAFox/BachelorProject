package Application.Entities.DTO;

import Application.Entities.Base.Employee;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class EmployeeAuthenticationDTO
{
  private Employee employee;
  private String email;
  private String password;
}
