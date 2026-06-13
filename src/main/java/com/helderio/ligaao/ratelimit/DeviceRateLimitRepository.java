package com.helderio.ligaao.ratelimit;

import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceRateLimitRepository extends JpaRepository<DeviceRateLimit, UUID> {
  long countByDeviceIdAndActionAndCreatedAtAfter(String deviceId, String action, Instant after);
}
