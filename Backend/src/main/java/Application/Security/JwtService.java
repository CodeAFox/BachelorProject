package Application.Security;

import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@AllArgsConstructor
public class JwtService
{
  private final JwtEncoder encoder;
  private final JwtDecoder decoder;

  /**
   * Method for generating a JWT
   * @param employee The {@link UserDetails} containing user sensitive information
   * @return The generated JWT
   */
  public String generateToken(UserDetails employee)
  {
    Instant now = Instant.now();
    String scope = employee.getAuthorities().stream().findFirst().orElseThrow().getAuthority();

    JwtClaimsSet claims = JwtClaimsSet.builder()
        .issuer("self")
        .issuedAt(now)
        .expiresAt(now.plus(1, ChronoUnit.HOURS))
        .subject(employee.getUsername())
        .claim("role", scope)
        .build();

    var encoderParameters = JwtEncoderParameters.from(JwsHeader.with(
        MacAlgorithm.HS256).build(), claims);
    return encoder.encode(encoderParameters).getTokenValue();
  }

  /**
   * Method for extracting the email from a JWT
   * @param token The JWT
   * @return The extracted email
   */
  public String extractEmail(String token)
  {
    Jwt jwt = decoder.decode(token);
    return jwt.getClaim("sub");
  }

  /**
   * Method for extracting the expiration time from a JWT
   * @param token The JWT
   * @return The expiration time
   */
  public Long extractExpirationTime(String token)
  {
    Jwt jwt = decoder.decode(token);
    var exp = (Instant) jwt.getClaim("exp");
    return exp.toEpochMilli();
  }

  /**
   * Method for checking whether a JWT is expired or not
   * @param token The JWT
   * @return True if the token is expired, false if not
   */
  private boolean isTokenExpired(String token)
  {
    return (extractExpirationTime(token) < Instant.now().toEpochMilli());
  }

  /**
   * Method for validating a JWT
   * @param token The JWT
   * @param userDetails The user who the JWT belongs to
   * @return Whether the JWT is valid or not
   */
  public boolean validateToken(String token, UserDetails userDetails)
  {
    final String email = extractEmail(token);
    return (email.equals(userDetails.getUsername()) && !isTokenExpired(token));
  }
}
