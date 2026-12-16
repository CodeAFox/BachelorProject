package Application.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordEncoderHelper
{
  /**
   * Method for distributing the {@link org.springframework.security.crypto.password.PasswordEncoder} used by the system
   * @return The {@link org.springframework.security.crypto.password.PasswordEncoder} used
   */
  @Bean
  public org.springframework.security.crypto.password.PasswordEncoder passwordEncoder()
  {
    return new BCryptPasswordEncoder(10);
  }
}
