package com.helderio.ligaao.station;

import com.helderio.ligaao.common.StationApproval;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StationRepository extends JpaRepository<Station, UUID> {
  List<Station> findByStatusOrderByCreatedAtDesc(StationApproval status);
  List<Station> findBySubmittedByUserIdOrderByCreatedAtDesc(UUID userId);
  List<Station> findBySubmittedByDeviceIdOrderByCreatedAtDesc(String deviceId);
}
