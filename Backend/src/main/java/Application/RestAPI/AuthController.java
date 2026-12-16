package Application.RestAPI;

import Application.Entities.DTO.EmployeeAuthenticationDTO;
import Application.Entities.Security.AuthRequest;
import Application.Manager.Manager;
import Application.Security.JwtService;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
public class AuthController
{
  private final Manager manager;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;

  /**
   * REST API endpoint for registering a new Employee, can only be accessed by accounts with Managerial rights
   * @param employee The {@link EmployeeAuthenticationDTO} to be added
   */
  @PostMapping("/auth/addNewEmployee")
  public void addNewEmployee(@RequestBody EmployeeAuthenticationDTO employee)
  {
    manager.getAuthUserDetailsManager().addEmployee(employee);
  }

  /**
   * REST API endpoint for logging in a user
   * @param authRequest The {@link AuthRequest} containing the password and email of the user
   * @return The JWT for the logged-in user
   */
  @PostMapping("auth/login")
  public String login(@RequestBody AuthRequest authRequest)
  {
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
    );

    if(authentication.isAuthenticated())
    {
      return jwtService.generateToken(manager.getAuthUserDetailsManager().loadUserByUsername(authRequest.getUsername()));
    }
    else
    {
      throw new UsernameNotFoundException("Invalid user request.");
    }
  }
}
