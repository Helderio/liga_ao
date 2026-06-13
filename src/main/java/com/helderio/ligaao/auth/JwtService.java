package com.helderio.ligaao.auth;

import com.helderio.ligaao.config.JwtProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final JwtProperties properties;
  private final SecretKey key;

  public JwtService(JwtProperties properties) {
    this.properties = properties;
    this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
  }

  public String createAccessToken(UserPrincipal principal) {
    var now = Instant.now();
    var expires = now.plusSeconds(properties.accessExpirationMinutes() * 60);
    List<String> roles = principal.roles().stream().map(Enum::name).toList();
    return Jwts.builder()
        .subject(principal.id().toString())
        .claim("email", principal.email())
        .claim("roles", roles)
        .issuedAt(Date.from(now))
        .expiration(Date.from(expires))
        .signWith(key)
        .compact();
  }

  public UUID parseUserId(String token) {
    var claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    return UUID.fromString(claims.getSubject());
  }
}
