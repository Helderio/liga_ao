package com.helderio.ligaao.auth;

import com.helderio.ligaao.user.AppUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {
  private final AppUserRepository users;

  public DatabaseUserDetailsService(AppUserRepository users) {
    this.users = users;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    return users.findByEmailIgnoreCase(username)
        .map(UserPrincipal::from)
        .orElseThrow(() -> new UsernameNotFoundException("Utilizador não encontrado."));
  }
}
