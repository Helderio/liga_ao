package com.helderio.ligaao.admin;

import com.helderio.ligaao.admin.AdminDtos.RoleRequest;
import com.helderio.ligaao.admin.AdminDtos.AdminManagerRequestDto;
import com.helderio.ligaao.admin.AdminDtos.AdminStationDto;
import com.helderio.ligaao.admin.AdminDtos.UpdateManagerRequestStatusRequest;
import com.helderio.ligaao.admin.AdminDtos.UpdateStationStatusRequest;
import com.helderio.ligaao.common.RequestStatus;
import com.helderio.ligaao.common.Role;
import com.helderio.ligaao.common.StationApproval;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
  private final AdminService adminService;

  public AdminController(AdminService adminService) {
    this.adminService = adminService;
  }

  @GetMapping("/stations")
  List<AdminStationDto> stations(@RequestParam(defaultValue = "pending") StationApproval status) {
    return adminService.stationsByStatus(status);
  }

  @PatchMapping("/stations/{id}")
  AdminStationDto updateStation(@PathVariable UUID id, @Valid @RequestBody UpdateStationStatusRequest request) {
    return adminService.updateStation(id, request);
  }

  @GetMapping("/manager-requests")
  List<AdminManagerRequestDto> managerRequests(@RequestParam(defaultValue = "pending") RequestStatus status) {
    return adminService.managerRequests(status);
  }

  @PatchMapping("/manager-requests/{id}")
  void updateManagerRequest(@PathVariable UUID id, @Valid @RequestBody UpdateManagerRequestStatusRequest request) {
    adminService.updateManagerRequest(id, request);
  }

  @PostMapping("/users/{id}/roles")
  void addRole(@PathVariable UUID id, @Valid @RequestBody RoleRequest request) {
    adminService.addRole(id, request.role());
  }

  @DeleteMapping("/users/{id}/roles/{role}")
  void removeRole(@PathVariable UUID id, @PathVariable Role role) {
    adminService.removeRole(id, role);
  }
}
