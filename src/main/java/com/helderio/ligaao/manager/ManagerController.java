package com.helderio.ligaao.manager;

import com.helderio.ligaao.manager.ManagerDtos.AmIManagerResponse;
import com.helderio.ligaao.manager.ManagerDtos.ManagedStationDto;
import com.helderio.ligaao.manager.ManagerDtos.ManagerRequestCreate;
import com.helderio.ligaao.manager.ManagerDtos.ManagerRequestDto;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ManagerController {
  private final ManagerService managerService;

  public ManagerController(ManagerService managerService) {
    this.managerService = managerService;
  }

  @GetMapping("/api/managers/me")
  List<ManagedStationDto> mine() {
    return managerService.mine();
  }

  @GetMapping("/api/managers/am-i-manager")
  AmIManagerResponse amIManager(@RequestParam UUID stationId) {
    return managerService.amIManager(stationId);
  }

  @PostMapping("/api/manager-requests")
  ManagerRequestDto createRequest(@Valid @RequestBody ManagerRequestCreate request) {
    return managerService.createRequest(request);
  }

  @GetMapping("/api/manager-requests/mine")
  List<ManagerRequestDto> myRequests() {
    return managerService.myRequests();
  }
}
