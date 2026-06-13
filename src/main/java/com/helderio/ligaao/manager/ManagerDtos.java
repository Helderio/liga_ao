package com.helderio.ligaao.manager;

import com.helderio.ligaao.common.ManagerRole;
import com.helderio.ligaao.common.RequestStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class ManagerDtos {
  private ManagerDtos() {}

  public record ManagedStationDto(UUID stationId, String stationName, ManagerRole role) {}
  public record AmIManagerResponse(boolean isManager) {}

  public record ManagerRequestCreate(
      UUID stationId,
      @Size(max = 160) String stationNameHint,
      @NotBlank @Size(max = 160) String fullName,
      @NotBlank @Size(max = 40) String phone,
      @Size(max = 500) String proof
  ) {}

  public record ManagerRequestDto(UUID id, UUID stationId, String stationNameHint, String fullName, String phone,
                                  String proof, RequestStatus status, Instant createdAt) {}
}
