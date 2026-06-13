package com.helderio.ligaao.report;

import com.helderio.ligaao.auth.CurrentUser;
import com.helderio.ligaao.common.ApiException;
import com.helderio.ligaao.common.ReportSource;
import com.helderio.ligaao.common.StationApproval;
import com.helderio.ligaao.manager.StationManagerRepository;
import com.helderio.ligaao.ratelimit.RateLimitService;
import com.helderio.ligaao.report.ReportDtos.ReportDto;
import com.helderio.ligaao.report.ReportDtos.SubmitOfficialReportRequest;
import com.helderio.ligaao.report.ReportDtos.SubmitReportRequest;
import com.helderio.ligaao.station.StationRepository;
import com.helderio.ligaao.user.AppUserRepository;
import java.time.Duration;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {
  private final ReportRepository reports;
  private final StationRepository stations;
  private final AppUserRepository users;
  private final StationManagerRepository managers;
  private final RateLimitService rateLimit;

  public ReportService(ReportRepository reports, StationRepository stations, AppUserRepository users,
      StationManagerRepository managers, RateLimitService rateLimit) {
    this.reports = reports;
    this.stations = stations;
    this.users = users;
    this.managers = managers;
    this.rateLimit = rateLimit;
  }

  @Transactional
  public ReportDto submit(SubmitReportRequest request) {
    validateReportFields(request.priceKz(), request.queueMinutes());
    var userId = CurrentUser.id();
    if (userId.isEmpty() && (request.deviceId() == null || request.deviceId().isBlank())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "device_required", "deviceId é obrigatório para reporte anónimo.");
    }
    var rateKey = userId.map(Object::toString).orElse(request.deviceId());
    var rateKeyType = userId.isPresent() ? "user" : "device";
    rateLimit.checkAndRecord(rateKey, rateKeyType, "report", 5, Duration.ofMinutes(10));

    var station = stations.findById(request.stationId())
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "station_not_found", "Posto não encontrado."));
    var report = new Report();
    report.setStation(station);
    report.setFuelType(request.fuelType());
    report.setStatus(request.status());
    report.setPriceKz(request.priceKz());
    report.setQueueMinutes(request.queueMinutes());
    report.setNote(request.note());
    report.setSource(ReportSource.community);
    report.setDeviceId(request.deviceId());
    userId.flatMap(users::findById).ifPresent(report::setUser);

    if (station.getStatus() == StationApproval.pending) {
      station.setConfirmationsCount(station.getConfirmationsCount() + 1);
      if (station.getConfirmationsCount() >= 3) {
        station.setStatus(StationApproval.approved);
      }
      stations.save(station);
    }
    return ReportMapper.toDto(reports.save(report));
  }

  @Transactional
  public ReportDto submitOfficial(SubmitOfficialReportRequest request) {
    validateReportFields(request.priceKz(), request.queueMinutes());
    var userId = CurrentUser.id()
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "Não autenticado."));
    if (!managers.existsByUserIdAndStationId(userId, request.stationId())) {
      throw new ApiException(HttpStatus.FORBIDDEN, "not_station_manager", "Apenas gestores do posto podem publicar reportes oficiais.");
    }
    var station = stations.findById(request.stationId())
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "station_not_found", "Posto não encontrado."));
    var report = new Report();
    report.setStation(station);
    report.setFuelType(request.fuelType());
    report.setStatus(request.status());
    report.setPriceKz(request.priceKz());
    report.setQueueMinutes(request.queueMinutes());
    report.setNote(request.note());
    report.setSource(ReportSource.official);
    users.findById(userId).ifPresent(report::setUser);
    return ReportMapper.toDto(reports.save(report));
  }

  private void validateReportFields(Integer priceKz, Integer queueMinutes) {
    if (priceKz != null && (priceKz < 0 || priceKz > 100_000)) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_price", "priceKz deve estar entre 0 e 100000.");
    }
    if (queueMinutes != null && (queueMinutes < 0 || queueMinutes > 600)) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_queue", "queueMinutes deve estar entre 0 e 600.");
    }
  }
}
