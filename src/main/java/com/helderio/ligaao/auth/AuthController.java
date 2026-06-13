package com.helderio.ligaao.auth;

import com.helderio.ligaao.auth.AuthDtos.AuthResponse;
import com.helderio.ligaao.auth.AuthDtos.LoginRequest;
import com.helderio.ligaao.auth.AuthDtos.LogoutRequest;
import com.helderio.ligaao.auth.AuthDtos.RefreshRequest;
import com.helderio.ligaao.auth.AuthDtos.RegisterRequest;
import com.helderio.ligaao.auth.AuthDtos.UserSummary;
import com.helderio.ligaao.common.ApiException;
import com.helderio.ligaao.user.AppUserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthService authService;
  private final AppUserRepository users;

  public AuthController(AuthService authService, AppUserRepository users) {
    this.authService = authService;
    this.users = users;
  }

  @PostMapping("/register")
  AuthResponse register(@Valid @RequestBody RegisterRequest request) {
    return authService.register(request);
  }

  @PostMapping("/login")
  AuthResponse login(@Valid @RequestBody LoginRequest request) {
    return authService.login(request);
  }

  @PostMapping("/refresh")
  AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
    return authService.refresh(request);
  }

  @PostMapping("/logout")
  void logout(@Valid @RequestBody LogoutRequest request) {
    authService.logout(request.refreshToken());
  }

  @GetMapping("/me")
  UserSummary me() {
    var userId = CurrentUser.id().orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "Não autenticado."));
    var user = users.findWithRolesById(userId)
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "Não autenticado."));
    return authService.summary(user);
  }
}
