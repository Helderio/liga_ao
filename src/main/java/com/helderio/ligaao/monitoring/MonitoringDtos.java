package com.helderio.ligaao.monitoring;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class MonitoringDtos {
  private MonitoringDtos() {}

  public record ErrorLogDto(UUID id, String functionName, String errorMessage, String errorCode,
                            UUID userId, String deviceIdHash, Map<String, Object> context, Instant createdAt) {}
  public record FunctionCountDto(String functionName, long total, String level) {}
  public record DeviceCountDto(String deviceIdHash, long total) {}
  public record ErrorMonitoringDto(long lastHourTotal, long last24hTotal, List<ErrorLogDto> recent,
                                   List<FunctionCountDto> perFunctionLastHour, List<DeviceCountDto> topDevices) {}
}
