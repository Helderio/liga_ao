package com.helderio.ligaao.monitoring;

import com.helderio.ligaao.monitoring.MonitoringDtos.ErrorLogDto;
import com.helderio.ligaao.monitoring.MonitoringDtos.ErrorMonitoringDto;
import com.helderio.ligaao.monitoring.MonitoringDtos.DeviceCountDto;
import com.helderio.ligaao.monitoring.MonitoringDtos.FunctionCountDto;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MonitoringService {
  private final ServerErrorLogRepository logs;

  public MonitoringService(ServerErrorLogRepository logs) {
    this.logs = logs;
  }

  @Transactional(readOnly = true)
  public ErrorMonitoringDto dashboard() {
    var now = Instant.now();
    var lastHour = now.minusSeconds(3600);
    var recent = logs.findByOrderByCreatedAtDesc(PageRequest.of(0, 50)).stream().map(this::toDto).toList();
    var perFunction = logs.countByFunctionSince(lastHour).stream()
        .map(row -> new FunctionCountDto(row.getFunctionName(), row.getTotal(), level(row.getTotal())))
        .toList();
    var topDevices = logs.topDevicesSince(now.minusSeconds(86400), PageRequest.of(0, 5)).stream()
        .map(row -> new DeviceCountDto(row.getDeviceIdHash(), row.getTotal()))
        .toList();
    return new ErrorMonitoringDto(logs.countByCreatedAtAfter(lastHour), logs.countByCreatedAtAfter(now.minusSeconds(86400)),
        recent, perFunction, topDevices);
  }

  private String level(long total) {
    if (total >= 30) {
      return "CRITICAL";
    }
    if (total >= 10) {
      return "HIGH";
    }
    return "INFO";
  }

  private ErrorLogDto toDto(ServerErrorLog log) {
    return new ErrorLogDto(log.getId(), log.getFunctionName(), log.getErrorMessage(), log.getErrorCode(),
        log.getUserId(), log.getDeviceIdHash(), log.getContext(), log.getCreatedAt());
  }
}
