package com.helderio.ligaao.user;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
  boolean existsByEmailIgnoreCase(String email);

  @EntityGraph(attributePaths = "roles")
  Optional<AppUser> findByEmailIgnoreCase(String email);

  @EntityGraph(attributePaths = "roles")
  @Query("select u from AppUser u where u.id = :id")
  Optional<AppUser> findWithRolesById(UUID id);
}
