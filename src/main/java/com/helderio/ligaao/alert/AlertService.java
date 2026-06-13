package com.helderio.ligaao.alert;

import com.helderio.ligaao.alert.AlertDtos.AlertDto;
import com.helderio.ligaao.alert.AlertDtos.ToggleAlertRequest;
import com.helderio.ligaao.auth.CurrentUser;
import com.helderio.ligaao.common.ApiException;
import com.helderio.ligaao.station.StationRepository;
import com.helderio.ligaao.user.AppUserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlertService {
  private final ProximityAlertRepository alerts;
  private final StationRepository stations;
  private final AppUserRepository users;

  public AlertService(ProximityAlertRepository alerts, StationRepository stations, AppUserRepository users) {
    this.alerts = alerts;
    this.stations = stations;
    this.users = users;
  }

  @Transactional(readOnly = true)
  public List<AlertDto> listMine() {
    var userId = CurrentUser.id().orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "Não autenticado."));
    return alerts.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toDto).toList();
  }

  @Transactional
  public void toggle(ToggleAlertRequest request) {
    var userId = CurrentUser.id().orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "Não autenticado."));
    if (!request.active()) {
      alerts.deleteByUserIdAndStationIdAndFuelType(userId, request.stationId(), request.fuelType());
      return;
    }
    var alert = alerts.findByUserIdAndStationIdAndFuelType(userId, request.stationId(), request.fuelType())
        .orElseGet(ProximityAlert::new);
    alert.setActive(true);
    alert.setFuelType(request.fuelType());
    alert.setUser(users.findById(userId).orElseThrow());
    alert.setStation(stations.findById(request.stationId())
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "station_not_found", "Posto não encontrado.")));
    alerts.save(alert);
  }

  private AlertDto toDto(ProximityAlert alert) {
    return new AlertDto(alert.getId(), alert.getStation().getId(), alert.getStation().getName(),
        alert.getFuelType(), alert.isActive(), alert.getCreatedAt());
  }
}
