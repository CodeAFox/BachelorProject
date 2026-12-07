package Application.RestAPI;

import Application.Entities.DTO.EmployeeAuthenticationDTO;
import Application.Entities.Security.AuthRequest;
import Application.Manager.Manager;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
public class AuthController
{
  private final Manager manager;

  @PostMapping("/auth/addNewEmployee")
  public void addNewEmployee(@RequestBody EmployeeAuthenticationDTO employee)
  {
    manager.getAuthUserDetailsManager().addEmployee(employee);
  }
}
