package com.helderio.ligaao.user;

import com.helderio.ligaao.common.Role;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {
  boolean existsByUserIdAndRole(UUID userId, Role role);
  long countByUserId(UUID userId);
  void deleteByUserIdAndRole(UUID userId, Role role);
}
