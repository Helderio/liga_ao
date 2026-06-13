package com.helderio.ligaao.auth;

import com.helderio.ligaao.auth.AuthDtos.AuthResponse;
import com.helderio.ligaao.auth.AuthDtos.LoginRequest;
import com.helderio.ligaao.auth.AuthDtos.RefreshRequest;
import com.helderio.ligaao.auth.AuthDtos.RegisterRequest;
import com.helderio.ligaao.auth.AuthDtos.UserSummary;
import com.helderio.ligaao.common.ApiException;
import com.helderio.ligaao.common.Role;
import com.helderio.ligaao.config.JwtProperties;
import com.helderio.ligaao.user.AppUser;
import com.helderio.ligaao.user.AppUserRepository;
import com.helderio.ligaao.user.UserRole;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
  private final AppUserRepository users;
  private final RefreshTokenRepository refreshTokens;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final JwtProperties jwtProperties;
  private final SecureRandom secureRandom = new SecureRandom();

  public AuthService(AppUserRepository users, RefreshTokenRepository refreshTokens, PasswordEncoder passwordEncoder,
      JwtService jwtService, JwtProperties jwtProperties) {
    this.users = users;
    this.refreshTokens = refreshTokens;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.jwtProperties = jwtProperties;
  }

  @Transactional
  public AuthResponse register(RegisterRequest request) {
    if (users.existsByEmailIgnoreCase(request.email())) {
      throw new ApiException(HttpStatus.CONFLICT, "email_exists", "Este email já está registado.");
    }
    var user = new AppUser();
    user.setEmail(request.email().trim().toLowerCase());
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setDisplayName(request.displayName());
    var role = new UserRole();
    role.setUser(user);
    role.setRole(Role.user);
    user.getRoles().add(role);
    users.save(user);
    return issueTokens(user);
  }

  @Transactional
  public AuthResponse login(LoginRequest request) {
    var user = users.findByEmailIgnoreCase(request.email())
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "invalid_credentials", "Credenciais inválidas."));
    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "invalid_credentials", "Credenciais inválidas.");
    }
    return issueTokens(user);
  }

  @Transactional
  public AuthResponse refresh(RefreshRequest request) {
    var tokenHash = TokenHashing.sha256(request.refreshToken());
    var token = refreshTokens.findByTokenHash(tokenHash)
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "invalid_refresh_token", "Refresh token inválido."));
    if (token.getRevokedAt() != null || token.getExpiresAt().isBefore(Instant.now())) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "invalid_refresh_token", "Refresh token inválido.");
    }
    token.setRevokedAt(Instant.now());
    return issueTokens(token.getUser());
  }

  @Transactional
  public void logout(String refreshToken) {
    refreshTokens.findByTokenHash(TokenHashing.sha256(refreshToken)).ifPresent(token -> token.setRevokedAt(Instant.now()));
  }

  private AuthResponse issueTokens(AppUser user) {
    var principal = UserPrincipal.from(user);
    var rawRefreshToken = randomToken();
    var refreshToken = new RefreshToken();
    refreshToken.setUser(user);
    refreshToken.setTokenHash(TokenHashing.sha256(rawRefreshToken));
    refreshToken.setExpiresAt(Instant.now().plusSeconds(jwtProperties.refreshExpirationDays() * 24 * 60 * 60));
    refreshTokens.save(refreshToken);
    return new AuthResponse(jwtService.createAccessToken(principal), rawRefreshToken, summary(user));
  }

  public UserSummary summary(AppUser user) {
    var roles = user.getRoles().stream().map(userRole -> userRole.getRole().name()).sorted().toList();
    return new UserSummary(user.getId(), user.getEmail(), user.getDisplayName(), user.getPoints(), roles);
  }

  private String randomToken() {
    var bytes = new byte[48];
    secureRandom.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }
}
