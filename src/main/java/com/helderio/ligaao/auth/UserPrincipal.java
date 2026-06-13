package com.helderio.ligaao.auth;

import com.helderio.ligaao.common.Role;
import com.helderio.ligaao.user.AppUser;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public record UserPrincipal(UUID id, String email, String password, Set<Role> roles) implements UserDetails {
  public static UserPrincipal from(AppUser user) {
    var roles = user.getRoles().stream().map(userRole -> userRole.getRole()).collect(Collectors.toSet());
    return new UserPrincipal(user.getId(), user.getEmail(), user.getPasswordHash(), roles);
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return roles.stream()
        .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name().toUpperCase()))
        .toList();
  }

  @Override public String getPassword() { return password; }
  @Override public String getUsername() { return email; }
}
