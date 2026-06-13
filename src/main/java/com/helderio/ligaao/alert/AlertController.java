package com.helderio.ligaao.alert;

import com.helderio.ligaao.alert.AlertDtos.AlertDto;
import com.helderio.ligaao.alert.AlertDtos.ToggleAlertRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
  private final AlertService alertService;

  public AlertController(AlertService alertService) {
    this.alertService = alertService;
  }

  @GetMapping
  List<AlertDto> listMine() {
    return alertService.listMine();
  }

  @PutMapping
  void toggle(@Valid @RequestBody ToggleAlertRequest request) {
    alertService.toggle(request);
  }
}
