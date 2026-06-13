package com.helderio.ligaao.alert;

import com.helderio.ligaao.common.FuelType;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public final class AlertDtos {
  private AlertDtos() {}

  public record ToggleAlertRequest(@NotNull UUID stationId, @NotNull FuelType fuelType, boolean active) {}

  public record AlertDto(UUID id, UUID stationId, String stationName, FuelType fuelType, boolean active, Instant createdAt) {}
}
