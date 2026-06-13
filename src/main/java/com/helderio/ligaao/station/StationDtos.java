package com.helderio.ligaao.station;

import com.helderio.ligaao.common.FuelType;
import com.helderio.ligaao.common.ReportSource;
import com.helderio.ligaao.common.StationApproval;
import com.helderio.ligaao.common.StationStockStatus;
import com.helderio.ligaao.report.ReportDtos.ReportDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class StationDtos {
  private StationDtos() {}

  public record SubmitStationRequest(
      @NotBlank @Size(max = 160) String name,
      @Size(max = 80) String brand,
      @Size(max = 240) String address,
      @Size(max = 80) String province,
      @NotNull Double lat,
      @NotNull Double lng,
      @Size(min = 6, max = 80) String deviceId
  ) {}

  public record LatestStatusDto(
      FuelType fuelType,
      StationStockStatus status,
      Integer priceKz,
      Integer queueMinutes,
      ReportSource source,
      Instant reportedAt
  ) {}

  public record StationDto(
      UUID id,
      String name,
      String brand,
      String address,
      String province,
      double lat,
      double lng,
      StationApproval status,
      int confirmationsCount,
      Instant createdAt,
      Map<FuelType, LatestStatusDto> latest
  ) {}

  public record StationDetailDto(StationDto station, List<ReportDto> reports) {}
}
