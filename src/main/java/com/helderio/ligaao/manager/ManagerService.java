package com.helderio.ligaao.manager;

import com.helderio.ligaao.auth.CurrentUser;
import com.helderio.ligaao.common.ApiException;
import com.helderio.ligaao.manager.ManagerDtos.AmIManagerResponse;
import com.helderio.ligaao.manager.ManagerDtos.ManagedStationDto;
import com.helderio.ligaao.manager.ManagerDtos.ManagerRequestCreate;
import com.helderio.ligaao.manager.ManagerDtos.ManagerRequestDto;
import com.helderio.ligaao.station.StationRepository;
import com.helderio.ligaao.user.AppUserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ManagerService {
  private final StationManagerRepository managers;
  private final StationManagerRequestRepository requests;
  private final AppUserRepository users;
  private final StationRepository stations;

  public ManagerService(StationManagerRepository managers, StationManagerRequestRepository requests,
      AppUserRepository users, StationRepository stations) {
    this.managers = managers;
    this.requests = requests;
    this.users = users;
    this.stations = stations;
  }

  @Transactional(readOnly = true)
  public List<ManagedStationDto> mine() {
    var userId = currentUserId();
    return managers.findByUserIdOrderByCreatedAtDesc(userId).stream()
        .map(manager -> new ManagedStationDto(manager.getStation().getId(), manager.getStation().getName(), manager.getRole()))
        .toList();
  }

  @Transactional(readOnly = true)
  public AmIManagerResponse amIManager(java.util.UUID stationId) {
    return new AmIManagerResponse(managers.existsByUserIdAndStationId(currentUserId(), stationId));
  }

  @Transactional
  public ManagerRequestDto createRequest(ManagerRequestCreate request) {
    if (request.stationId() == null && (request.stationNameHint() == null || request.stationNameHint().isBlank())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "station_reference_required",
          "É necessário indicar stationId ou stationNameHint.");
    }
    var entity = new StationManagerRequest();
    entity.setUser(users.findById(currentUserId()).orElseThrow());
    if (request.stationId() != null) {
      entity.setStation(stations.findById(request.stationId())
          .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "station_not_found", "Posto não encontrado.")));
    }
    entity.setStationNameHint(request.stationNameHint());
    entity.setFullName(request.fullName());
    entity.setPhone(request.phone());
    entity.setProof(request.proof());
    return toDto(requests.save(entity));
  }

  @Transactional(readOnly = true)
  public List<ManagerRequestDto> myRequests() {
    return requests.findTop10ByUserIdOrderByCreatedAtDesc(currentUserId()).stream().map(this::toDto).toList();
  }

  private java.util.UUID currentUserId() {
    return CurrentUser.id().orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "Não autenticado."));
  }

  private ManagerRequestDto toDto(StationManagerRequest request) {
    var stationId = request.getStation() == null ? null : request.getStation().getId();
    return new ManagerRequestDto(request.getId(), stationId, request.getStationNameHint(), request.getFullName(),
        request.getPhone(), request.getProof(), request.getStatus(), request.getCreatedAt());
  }
}
