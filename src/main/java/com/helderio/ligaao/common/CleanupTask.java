package com.helderio.ligaao.common;

import com.helderio.ligaao.monitoring.ServerErrorLogRepository;
import com.helderio.ligaao.ratelimit.DeviceRateLimitRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CleanupTask {
  private static final Logger log = LoggerFactory.getLogger(CleanupTask.class);
  private final DeviceRateLimitRepository rateLimitRepository;
  private final ServerErrorLogRepository errorLogRepository;

  public CleanupTask(DeviceRateLimitRepository rateLimitRepository, ServerErrorLogRepository errorLogRepository) {
    this.rateLimitRepository = rateLimitRepository;
    this.errorLogRepository = errorLogRepository;
  }

  @Scheduled(cron = "${app.cleanup.rate-limits.cron:0 0 3 * * ?}")
  @Transactional
  public void cleanupRateLimits() {
    log.info("Starting cleanup of expired rate limits...");
    var cutoff = Instant.now().minus(24, ChronoUnit.HOURS);
    int deleted = rateLimitRepository.deleteByCreatedAtBefore(cutoff);
    log.info("Cleanup of rate limits completed. Deleted {} records.", deleted);
  }

  @Scheduled(cron = "${app.cleanup.error-logs.cron:0 0 4 * * ?}")
  @Transactional
  public void cleanupErrorLogs() {
    log.info("Starting cleanup of old server error logs...");
    var cutoff = Instant.now().minus(30, ChronoUnit.DAYS);
    int deleted = errorLogRepository.deleteByCreatedAtBefore(cutoff);
    log.info("Cleanup of server error logs completed. Deleted {} records.", deleted);
  }
}
