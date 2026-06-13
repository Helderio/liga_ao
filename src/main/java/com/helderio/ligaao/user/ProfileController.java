package com.helderio.ligaao.user;

import com.helderio.ligaao.auth.AuthDtos.UserSummary;
import com.helderio.ligaao.auth.AuthService;
import com.helderio.ligaao.auth.CurrentUser;
import com.helderio.ligaao.common.ApiException;
import com.helderio.ligaao.user.ProfileDtos.UpdateProfileRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/users/me")
public class ProfileController {
  private final AppUserRepository users;
  private final AuthService authService;

  public ProfileController(AppUserRepository users, AuthService authService) {
    this.users = users;
    this.authService = authService;
  }

  @GetMapping
  UserSummary me() {
    return authService.summary(currentUser());
  }

  @PatchMapping
  @Transactional
  UserSummary update(@Valid @RequestBody UpdateProfileRequest request) {
    var user = currentUser();
    user.setDisplayName(request.displayName());
    return authService.summary(user);
  }

  private AppUser currentUser() {
    var userId = CurrentUser.id().orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "Não autenticado."));
    return users.findWithRolesById(userId)
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "Não autenticado."));
  }
}
