package com.helderio.ligaao.station;

import com.helderio.ligaao.auth.CurrentUser;
import com.helderio.ligaao.common.AngolaProvinces;
import com.helderio.ligaao.common.ApiException;
import com.helderio.ligaao.common.FuelType;
import com.helderio.ligaao.common.GeoUtils;
import com.helderio.ligaao.common.ReportSource;
import com.helderio.ligaao.common.Role;
import com.helderio.ligaao.common.StationApproval;
import com.helderio.ligaao.common.StationStockStatus;
import com.helderio.ligaao.ratelimit.RateLimitService;
import com.helderio.ligaao.report.ReportMapper;
import com.helderio.ligaao.report.ReportRepository;
import com.helderio.ligaao.station.StationDtos.LatestStatusDto;
import com.helderio.ligaao.station.StationDtos.StationDetailDto;
import com.helderio.ligaao.station.StationDtos.StationDto;
import com.helderio.ligaao.station.StationDtos.SubmitStationRequest;
import com.helderio.ligaao.user.AppUserRepository;
import java.time.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StationService {
  private final StationRepository stations;
  private final ReportRepository reports;
  private final AppUserRepository users;
  private final RateLimitService rateLimit;

  public StationService(StationRepository stations, ReportRepository reports, AppUserRepository users, RateLimitService rateLimit) {
    this.stations = stations;
    this.reports = reports;
    this.users = users;
    this.rateLimit = rateLimit;
  }

  @Transactional(readOnly = true)
  public List<StationDto> listApproved() {
    var latest = latestByStation();
    return stations.findByStatusOrderByCreatedAtDesc(StationApproval.approved).stream()
        .map(station -> toDto(station, latest.getOrDefault(station.getId(), Map.of())))
        .toList();
  }

  @Transactional(readOnly = true)
  public StationDetailDto detail(UUID id) {
    var station = visibleStation(id);
    var latest = latestByStation().getOrDefault(station.getId(), Map.of());
    var reportDtos = reports.findTop30ByStationIdOrderByCreatedAtDesc(id).stream().map(ReportMapper::toDto).toList();
    return new StationDetailDto(toDto(station, latest), reportDtos);
  }

  @Transactional
  public StationDto submit(SubmitStationRequest request) {
    if (!GeoUtils.isInsideAngola(request.lat(), request.lng())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "outside_angola", "A localização deve estar dentro de Angola.");
    }
    var userId = CurrentUser.id();
    if (userId.isEmpty() && (request.deviceId() == null || request.deviceId().isBlank())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "device_required", "deviceId é obrigatório para submissão anónima.");
    }
    var rateKey = userId.map(UUID::toString).orElse(request.deviceId());
    var rateKeyType = userId.isPresent() ? "user" : "device";
    rateLimit.checkAndRecord(rateKey, rateKeyType, "station_submit", 1, Duration.ofHours(1));

    var station = new Station();
    station.setName(request.name());
    station.setBrand(request.brand());
    station.setAddress(request.address());
    station.setProvince(AngolaProvinces.normalizeOrThrow(request.province()));
    station.setLat(request.lat());
    station.setLng(request.lng());
    station.setStatus(StationApproval.pending);
    userId.flatMap(users::findById).ifPresent(station::setSubmittedByUser);
    station.setSubmittedByDeviceId(request.deviceId());
    stations.save(station);
    return toDto(station, Map.of());
  }

  @Transactional(readOnly = true)
  public List<StationDto> mine(String deviceId) {
    var latest = latestByStation();
    var userId = CurrentUser.id();
    var result = userId
        .map(stations::findBySubmittedByUserIdOrderByCreatedAtDesc)
        .orElseGet(() -> {
          if (deviceId == null || deviceId.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "device_required", "deviceId é obrigatório.");
          }
          return stations.findBySubmittedByDeviceIdOrderByCreatedAtDesc(deviceId);
        });
    return result.stream().map(station -> toDto(station, latest.getOrDefault(station.getId(), Map.of()))).toList();
  }

  Station visibleStation(UUID id) {
    var station = stations.findById(id)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "station_not_found", "Posto não encontrado."));
    if (station.getStatus() == StationApproval.approved || isAdmin() || isSubmitter(station)) {
      return station;
    }
    throw new ApiException(HttpStatus.NOT_FOUND, "station_not_found", "Posto não encontrado.");
  }

  private boolean isSubmitter(Station station) {
    var userId = CurrentUser.id();
    return userId.isPresent() && station.getSubmittedByUser() != null && userId.get().equals(station.getSubmittedByUser().getId());
  }

  private boolean isAdmin() {
    return CurrentUser.principal().map(principal -> principal.roles().contains(Role.admin)).orElse(false);
  }

  private Map<UUID, Map<FuelType, LatestStatusDto>> latestByStation() {
    Map<UUID, Map<FuelType, LatestStatusDto>> result = new java.util.HashMap<>();
    for (var row : reports.findLatestStatuses()) {
      var fuelType = FuelType.valueOf(row.getFuelType());
      result.computeIfAbsent(row.getStationId(), ignored -> new EnumMap<>(FuelType.class))
          .put(fuelType, new LatestStatusDto(
              fuelType,
              StationStockStatus.valueOf(row.getStatus()),
              row.getPriceKz(),
              row.getQueueMinutes(),
              ReportSource.valueOf(row.getSource()),
              row.getReportedAt()));
    }
    return result;
  }

  private StationDto toDto(Station station, Map<FuelType, LatestStatusDto> latest) {
    return new StationDto(station.getId(), station.getName(), station.getBrand(), station.getAddress(), station.getProvince(),
        station.getLat(), station.getLng(), station.getStatus(), station.getConfirmationsCount(), station.getCreatedAt(), latest);
  }
}
