package com.helderio.ligaao.auth;

import java.util.Optional;
import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUser {
  private CurrentUser() {}

  public static Optional<UserPrincipal> principal() {
    var authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
      return Optional.empty();
    }
    return Optional.of(principal);
  }

  public static Optional<UUID> id() {
    return principal().map(UserPrincipal::id);
  }
}
