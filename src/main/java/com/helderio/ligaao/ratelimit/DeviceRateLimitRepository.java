package com.helderio.ligaao.ratelimit;

import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface DeviceRateLimitRepository extends JpaRepository<DeviceRateLimit, UUID> {
  long countByRateLimitKeyAndActionAndCreatedAtAfter(String rateLimitKey, String action, Instant after);

  @Modifying
  @Query("delete from DeviceRateLimit d where d.createdAt < :before")
  int deleteByCreatedAtBefore(Instant before);
}

