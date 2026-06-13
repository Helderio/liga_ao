package com.helderio.ligaao.admin;

import com.helderio.ligaao.common.ManagerRole;
import com.helderio.ligaao.common.RequestStatus;
import com.helderio.ligaao.common.Role;
import com.helderio.ligaao.common.StationApproval;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public final class AdminDtos {
  private AdminDtos() {}

  public record UpdateStationStatusRequest(@NotNull StationApproval status) {}
  public record UpdateManagerRequestStatusRequest(@NotNull RequestStatus status, ManagerRole managerRole) {}
  public record RoleRequest(@NotNull Role role) {}
  public record AdminStationDto(UUID id, String name, String brand, String address, String province,
                                double lat, double lng, StationApproval status, int confirmationsCount,
                                UUID submittedByUserId, String submittedByDeviceId, Instant createdAt) {}
  public record AdminManagerRequestDto(UUID id, UUID userId, UUID stationId, String stationNameHint,
                                       String fullName, String phone, String proof, RequestStatus status,
                                       Instant createdAt) {}
}
