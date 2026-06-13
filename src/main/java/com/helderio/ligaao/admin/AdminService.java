package com.helderio.ligaao.admin;

import com.helderio.ligaao.admin.AdminDtos.UpdateManagerRequestStatusRequest;
import com.helderio.ligaao.admin.AdminDtos.UpdateStationStatusRequest;
import com.helderio.ligaao.admin.AdminDtos.AdminManagerRequestDto;
import com.helderio.ligaao.admin.AdminDtos.AdminStationDto;
import com.helderio.ligaao.auth.CurrentUser;
import com.helderio.ligaao.common.ApiException;
import com.helderio.ligaao.common.ManagerRole;
import com.helderio.ligaao.common.RequestStatus;
import com.helderio.ligaao.common.Role;
import com.helderio.ligaao.common.StationApproval;
import com.helderio.ligaao.manager.StationManager;
import com.helderio.ligaao.manager.StationManagerRepository;
import com.helderio.ligaao.manager.StationManagerRequestRepository;
import com.helderio.ligaao.station.Station;
import com.helderio.ligaao.station.StationRepository;
import com.helderio.ligaao.user.AppUserRepository;
import com.helderio.ligaao.user.UserRole;
import com.helderio.ligaao.user.UserRoleRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {
  private final StationRepository stations;
  private final StationManagerRequestRepository managerRequests;
  private final StationManagerRepository managers;
  private final AppUserRepository users;
  private final UserRoleRepository roles;

  public AdminService(StationRepository stations, StationManagerRequestRepository managerRequests,
      StationManagerRepository managers, AppUserRepository users, UserRoleRepository roles) {
    this.stations = stations;
    this.managerRequests = managerRequests;
    this.managers = managers;
    this.users = users;
    this.roles = roles;
  }

  @Transactional(readOnly = true)
  public List<AdminStationDto> stationsByStatus(StationApproval status) {
    return stations.findByStatusOrderByCreatedAtDesc(status).stream().map(this::toAdminStationDto).toList();
  }

  @Transactional
  public AdminStationDto updateStation(UUID id, UpdateStationStatusRequest request) {
    var station = stations.findById(id)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "station_not_found", "Posto não encontrado."));
    station.setStatus(request.status());
    return toAdminStationDto(stations.save(station));
  }

  @Transactional(readOnly = true)
  public List<AdminManagerRequestDto> managerRequests(RequestStatus status) {
    return managerRequests.findByStatusOrderByCreatedAtAsc(status).stream().map(this::toAdminManagerRequestDto).toList();
  }

  @Transactional
  public void updateManagerRequest(UUID id, UpdateManagerRequestStatusRequest request) {
    var managerRequest = managerRequests.findById(id)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "request_not_found", "Pedido não encontrado."));
    if (managerRequest.getStatus() != RequestStatus.pending) {
      throw new ApiException(HttpStatus.CONFLICT, "request_already_processed", "Este pedido já foi processado.");
    }
    managerRequest.setStatus(request.status());
    if (request.status() == RequestStatus.approved) {
      if (managerRequest.getStation() == null) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "station_required", "Pedido aprovado precisa de stationId.");
      }
      if (!managers.existsByUserIdAndStationId(managerRequest.getUser().getId(), managerRequest.getStation().getId())) {
        var manager = new StationManager();
        manager.setUser(managerRequest.getUser());
        manager.setStation(managerRequest.getStation());
        manager.setRole(request.managerRole() == null ? ManagerRole.staff : request.managerRole());
        managers.save(manager);
      }
    }
  }

  @Transactional
  public void addRole(UUID userId, Role role) {
    preventSelfRoleChange(userId);
    if (roles.existsByUserIdAndRole(userId, role)) {
      return;
    }
    var user = users.findById(userId)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "user_not_found", "Utilizador não encontrado."));
    var entity = new UserRole();
    entity.setUser(user);
    entity.setRole(role);
    roles.save(entity);
  }

  @Transactional
  public void removeRole(UUID userId, Role role) {
    preventSelfRoleChange(userId);
    if (!users.existsById(userId)) {
      throw new ApiException(HttpStatus.NOT_FOUND, "user_not_found", "Utilizador não encontrado.");
    }
    if (!roles.existsByUserIdAndRole(userId, role)) {
      return;
    }
    if (roles.countByUserId(userId) <= 1) {
      throw new ApiException(HttpStatus.CONFLICT, "last_role", "Utilizador precisa de pelo menos uma role.");
    }
    roles.deleteByUserIdAndRole(userId, role);
  }

  private void preventSelfRoleChange(UUID userId) {
    if (CurrentUser.id().map(userId::equals).orElse(false)) {
      throw new ApiException(HttpStatus.FORBIDDEN, "self_role_change", "Um admin não pode alterar as próprias roles.");
    }
  }

  private AdminStationDto toAdminStationDto(Station station) {
    var submittedByUserId = station.getSubmittedByUser() == null ? null : station.getSubmittedByUser().getId();
    return new AdminStationDto(station.getId(), station.getName(), station.getBrand(), station.getAddress(),
        station.getProvince(), station.getLat(), station.getLng(), station.getStatus(), station.getConfirmationsCount(),
        submittedByUserId, station.getSubmittedByDeviceId(), station.getCreatedAt());
  }

  private AdminManagerRequestDto toAdminManagerRequestDto(com.helderio.ligaao.manager.StationManagerRequest request) {
    var stationId = request.getStation() == null ? null : request.getStation().getId();
    return new AdminManagerRequestDto(request.getId(), request.getUser().getId(), stationId, request.getStationNameHint(),
        request.getFullName(), request.getPhone(), request.getProof(), request.getStatus(), request.getCreatedAt());
  }
}
