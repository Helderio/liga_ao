package com.helderio.ligaao.station;

import com.helderio.ligaao.station.StationDtos.StationDetailDto;
import com.helderio.ligaao.station.StationDtos.StationDto;
import com.helderio.ligaao.station.StationDtos.SubmitStationRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stations")
public class StationController {
  private final StationService stationService;

  public StationController(StationService stationService) {
    this.stationService = stationService;
  }

  @GetMapping
  List<StationDto> list() {
    return stationService.listApproved();
  }

  @GetMapping("/{id}")
  StationDetailDto detail(@PathVariable UUID id) {
    return stationService.detail(id);
  }

  @PostMapping
  StationDto submit(@Valid @RequestBody SubmitStationRequest request) {
    return stationService.submit(request);
  }

  @GetMapping("/mine")
  List<StationDto> mine(@RequestParam(required = false) String deviceId) {
    return stationService.mine(deviceId);
  }
}
