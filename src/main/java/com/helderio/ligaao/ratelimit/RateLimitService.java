package com.helderio.ligaao.ratelimit;

import com.helderio.ligaao.common.ApiException;
import java.time.Duration;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RateLimitService {
  private final DeviceRateLimitRepository repository;

  public RateLimitService(DeviceRateLimitRepository repository) {
    this.repository = repository;
  }

  @Transactional
  public void checkAndRecord(String key, String keyType, String action, int limit, Duration window) {
    var since = Instant.now().minus(window);
    var count = repository.countByRateLimitKeyAndActionAndCreatedAtAfter(key, action, since);
    if (count >= limit) {
      throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "rate_limited", "Limite de pedidos atingido.");
    }
    var item = new DeviceRateLimit();
    item.setRateLimitKey(key);
    item.setKeyType(keyType);
    item.setAction(action);
    repository.save(item);
  }
}
