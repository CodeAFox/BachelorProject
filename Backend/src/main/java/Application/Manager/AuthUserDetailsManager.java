package Application.Manager;

import Application.Database.DatabaseManager;
import Application.Entities.DTO.EmployeeAuthenticationDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2UserAuthority;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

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


  public void addEmployee(EmployeeAuthenticationDTO employee)
  {
    employee.getEmployee().setEmail(employee.getEmail());
    employee.setPassword(encoder.encode(employee.getPassword()));

    dbs.getEmployeeDAO().addEmployee(employee);
  }
}
