package Application.Manager;

import Application.Database.DatabaseManager;
import Application.Entities.DTO.EmployeeAuthenticationDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Configurable
public class AuthUserDetailsManager implements UserDetailsService
{
  private final DatabaseManager dbs;
  private final PasswordEncoder encoder;

  @Autowired
  public AuthUserDetailsManager(DatabaseManager dbs, PasswordEncoder encoder)
  {
    this.dbs = dbs;
    this.encoder = encoder;
  }

  /**
   * Authentication method for retrieving a user through their email
   * @param email The email of the user
   * @return An entity containing all relevant information for further authentication
   * @throws UsernameNotFoundException thrown if the email given cannot be found in the database
   */
  @Override public UserDetails loadUserByUsername(String email)
      throws UsernameNotFoundException
  {
    EmployeeAuthenticationDTO employee = dbs.getEmployeeDAO().getEmployeeByEmail(email);
    if(employee == null)
    {
      throw new UsernameNotFoundException("Invalid username");
    }

    return new User(
        employee.getEmail(),
        employee.getPassword(),
        List.of(new SimpleGrantedAuthority(employee.getEmployee().getRole().name())));

  }

  /**
   * Method for adding an {@link EmployeeAuthenticationDTO} with their password hashed
   * @param employee The {@link EmployeeAuthenticationDTO} to be added
   */
  public void addEmployee(EmployeeAuthenticationDTO employee)
  {
    employee.setPassword(encoder.encode(employee.getPassword()));

    dbs.getEmployeeDAO().addEmployee(employee);
  }
}
