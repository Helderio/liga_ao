package com.helderio.ligaao.report;

import com.helderio.ligaao.common.FuelType;
import com.helderio.ligaao.common.ReportSource;
import com.helderio.ligaao.common.StationStockStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class ReportDtos {
  private ReportDtos() {}

  public record SubmitReportRequest(
      @NotNull UUID stationId,
      @NotNull FuelType fuelType,
      @NotNull StationStockStatus status,
      Integer priceKz,
      Integer queueMinutes,
      @Size(max = 280) String note,
      @Size(min = 6, max = 80) String deviceId
  ) {}

  public record SubmitOfficialReportRequest(
      @NotNull UUID stationId,
      @NotNull FuelType fuelType,
      @NotNull StationStockStatus status,
      Integer priceKz,
      Integer queueMinutes,
      @Size(max = 280) String note
  ) {}

  public record ReportDto(
      UUID id,
      UUID stationId,
      UUID userId,
      FuelType fuelType,
      StationStockStatus status,
      Integer priceKz,
      Integer queueMinutes,
      String note,
      ReportSource source,
      Instant createdAt
  ) {}
}
