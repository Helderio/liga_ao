package com.helderio.ligaao.auth;

import com.helderio.ligaao.common.Role;
import com.helderio.ligaao.config.BootstrapAdminProperties;
import com.helderio.ligaao.user.AppUser;
import com.helderio.ligaao.user.AppUserRepository;
import com.helderio.ligaao.user.UserRole;
import com.helderio.ligaao.user.UserRoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BootstrapAdminRunner implements CommandLineRunner {
  private final BootstrapAdminProperties properties;
  private final AppUserRepository users;
  private final UserRoleRepository roles;
  private final PasswordEncoder passwordEncoder;

  public BootstrapAdminRunner(BootstrapAdminProperties properties, AppUserRepository users,
      UserRoleRepository roles, PasswordEncoder passwordEncoder) {
    this.properties = properties;
    this.users = users;
    this.roles = roles;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  @Transactional
  public void run(String... args) {
    if (isBlank(properties.email()) || isBlank(properties.password())) {
      return;
    }
    var email = properties.email().trim().toLowerCase();
    var user = users.findByEmailIgnoreCase(email).orElseGet(() -> {
      var newUser = new AppUser();
      newUser.setEmail(email);
      newUser.setDisplayName(properties.displayName());
      newUser.setPasswordHash(passwordEncoder.encode(properties.password()));
      return users.save(newUser);
    });
    addRoleIfMissing(user, Role.user);
    addRoleIfMissing(user, Role.admin);
  }

  private void addRoleIfMissing(AppUser user, Role role) {
    if (roles.existsByUserIdAndRole(user.getId(), role)) {
      return;
    }
    var userRole = new UserRole();
    userRole.setUser(user);
    userRole.setRole(role);
    roles.save(userRole);
  }

  private boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}
