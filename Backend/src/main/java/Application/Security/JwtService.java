package Application.Security;

import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
@AllArgsConstructor
public class JwtService
{
  private final JwtEncoder encoder;
  private final JwtDecoder decoder;

  public String generateToken(UserDetails employee)
  {
    Instant now = Instant.now();
    String scope = employee.getAuthorities().stream().findFirst().get().getAuthority();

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

  public String extractEmail(String token)
  {
    Jwt jwt = decoder.decode(token);
    return jwt.getClaim("sub");
  }

  public Long extractExpirationTime(String token)
  {
    Jwt jwt = decoder.decode(token);
    var exp = (Instant) jwt.getClaim("exp");
    return exp.toEpochMilli();
  }

  private boolean isTokenExpired(String token)
  {
    return (extractExpirationTime(token) < Instant.now().toEpochMilli());
  }

  public boolean validateToken(String token, UserDetails userDetails)
  {
    final String email = extractEmail(token);
    return (email.equals(userDetails.getUsername()) && !isTokenExpired(token));
  }
}
