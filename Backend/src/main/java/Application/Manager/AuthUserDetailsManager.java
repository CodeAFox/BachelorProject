package Application.Manager;

import Application.Database.DatabaseManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AuthUserDetailsManager implements UserDetailsService
{
  private final DatabaseManager dbs;

  public AuthUserDetailsManager(DatabaseManager dbs)
  {
    this.dbs = dbs;
  }

  @Override public UserDetails loadUserByUsername(String username)
      throws UsernameNotFoundException
  {
    return null;
  }
}
