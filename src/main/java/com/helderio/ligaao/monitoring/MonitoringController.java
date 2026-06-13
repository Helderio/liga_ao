package com.helderio.ligaao.monitoring;

import com.helderio.ligaao.monitoring.MonitoringDtos.ErrorMonitoringDto;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/monitoring")
@PreAuthorize("hasRole('ADMIN')")
public class MonitoringController {
  private final MonitoringService monitoringService;

  public MonitoringController(MonitoringService monitoringService) {
    this.monitoringService = monitoringService;
  }

  @GetMapping("/errors")
  ErrorMonitoringDto errors() {
    return monitoringService.dashboard();
  }
}
