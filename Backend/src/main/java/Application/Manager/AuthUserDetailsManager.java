package Application.Manager;

import Application.Database.DatabaseManager;
import Application.Entities.DTO.EmployeeAuthenticationDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Configurable
public class AuthUserDetailsManager implements UserDetailsService
{
  private final DatabaseManager dbs;
  private final PasswordEncoder encoder;

  public AuthUserDetailsManager(DatabaseManager dbs, PasswordEncoder encoder)
  {
    this.dbs = dbs;
    this.encoder = encoder;
  }

  @Override public UserDetails loadUserByUsername(String username)
      throws UsernameNotFoundException
  {
    return null;
    // TODO
  }

  public void addEmployee(EmployeeAuthenticationDTO employee)
  {
    employee.setPassword(encoder.encode(employee.getPassword()));

    dbs.getEmployeeDAO().addEmployee(employee);
  }
}
